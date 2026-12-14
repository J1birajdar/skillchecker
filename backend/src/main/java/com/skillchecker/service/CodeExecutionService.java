package com.skillchecker.service;

import com.skillchecker.dto.assessment.CodeExecutionResultDto.TestCaseRunDto;
import com.skillchecker.entity.CodingProblem;
import com.skillchecker.entity.ProblemTestCase;
import com.skillchecker.exception.BadRequestException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.sql.*;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class CodeExecutionService {

    public record ExecutionOutcome(
            boolean compileSuccess,
            String compileError,
            int passedTests,
            int totalTests,
            int score,
            long totalTimeMs,
            List<TestCaseRunDto> testResults
    ) {}

    private final int timeoutSeconds;

    public CodeExecutionService(@Value("${app.runner.timeout-seconds:5}") int timeoutSeconds) {
        this.timeoutSeconds = timeoutSeconds;
    }

    public ExecutionOutcome execute(CodingProblem problem, String sourceCode, boolean samplesOnly) {
        List<ProblemTestCase> cases = problem.getTestCases().stream()
                .filter(tc -> !samplesOnly || tc.isSample())
                .toList();

        if (cases.isEmpty()) {
            cases = problem.getTestCases();
        }
        if (cases.isEmpty()) {
            throw new BadRequestException("This problem has no test cases configured.");
        }

        String lang = problem.getLanguage();
        return switch (lang) {
            case "Java" -> executeJava(sourceCode, cases);
            case "Python" -> executeScript("python", "solution.py", sourceCode, cases);
            case "JavaScript" -> executeScript("node", "solution.js", sourceCode, cases);
            case "SQL" -> executeSql(problem.getSetupSql(), sourceCode, cases);
            default -> throw new BadRequestException("Unsupported runtime language: " + lang);
        };
    }

    private ExecutionOutcome executeJava(String sourceCode, List<ProblemTestCase> cases) {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("sc-java-");
            Path javaFile = tempDir.resolve("Solution.java");
            Files.writeString(javaFile, sourceCode, StandardCharsets.UTF_8);

            ProcessRun compileRun = runProcess(
                    List.of("javac", "-encoding", "UTF-8", "Solution.java"),
                    tempDir,
                    "",
                    10
            );
            if (compileRun.exitCode != 0 || compileRun.timedOut) {
                String err = compileRun.timedOut ? "Compilation timed out." : cleanOutput(compileRun.stderr + "\n" + compileRun.stdout);
                return new ExecutionOutcome(false, err, 0, cases.size(), 0, compileRun.durationMs, List.of());
            }

            List<TestCaseRunDto> results = new ArrayList<>();
            int passed = 0;
            long totalMs = 0;
            int idx = 1;
            for (ProblemTestCase tc : cases) {
                ProcessRun run = runProcess(
                        List.of("java", "-Xmx128m", "-cp", tempDir.toString(), "Solution"),
                        tempDir,
                        tc.getInputData(),
                        timeoutSeconds
                );
                totalMs += run.durationMs;
                String actual = normalizeOutput(run.stdout);
                String expected = normalizeOutput(tc.getExpectedOutput());
                boolean ok = !run.timedOut && run.exitCode == 0 && actual.equals(expected);
                if (ok) passed++;

                String errMsg = run.timedOut
                        ? "Execution timed out (" + timeoutSeconds + "s limit)"
                        : (run.exitCode != 0 ? cleanOutput(run.stderr) : null);

                results.add(new TestCaseRunDto(
                        idx++,
                        tc.isSample(),
                        ok,
                        tc.isSample() ? tc.getInputData() : "[Hidden Input]",
                        tc.isSample() ? expected : "[Hidden Expected Output]",
                        tc.isSample() ? actual : (ok ? "Matched" : "Mismatch"),
                        errMsg,
                        run.durationMs
                ));
            }
            int score = (int) Math.round((passed * 100.0) / cases.size());
            return new ExecutionOutcome(true, null, passed, cases.size(), score, totalMs, results);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to run Java sandbox: " + e.getMessage(), e);
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private ExecutionOutcome executeScript(String binary, String fileName, String sourceCode, List<ProblemTestCase> cases) {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("sc-script-");
            Path scriptFile = tempDir.resolve(fileName);
            Files.writeString(scriptFile, sourceCode, StandardCharsets.UTF_8);

            List<TestCaseRunDto> results = new ArrayList<>();
            int passed = 0;
            long totalMs = 0;
            int idx = 1;

            for (ProblemTestCase tc : cases) {
                ProcessRun run = runProcess(
                        List.of(binary, scriptFile.toString()),
                        tempDir,
                        tc.getInputData(),
                        timeoutSeconds
                );
                totalMs += run.durationMs;
                String actual = normalizeOutput(run.stdout);
                String expected = normalizeOutput(tc.getExpectedOutput());
                boolean ok = !run.timedOut && run.exitCode == 0 && actual.equals(expected);
                if (ok) passed++;

                String errMsg = run.timedOut
                        ? "Execution timed out (" + timeoutSeconds + "s limit)"
                        : (run.exitCode != 0 ? cleanOutput(run.stderr) : null);

                results.add(new TestCaseRunDto(
                        idx++,
                        tc.isSample(),
                        ok,
                        tc.isSample() ? tc.getInputData() : "[Hidden Input]",
                        tc.isSample() ? expected : "[Hidden Expected Output]",
                        tc.isSample() ? actual : (ok ? "Matched" : "Mismatch"),
                        errMsg,
                        run.durationMs
                ));
            }

            int score = (int) Math.round((passed * 100.0) / cases.size());
            return new ExecutionOutcome(true, null, passed, cases.size(), score, totalMs, results);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to run " + binary + " sandbox: " + e.getMessage(), e);
        } finally {
            deleteRecursively(tempDir);
        }
    }

    private ExecutionOutcome executeSql(String setupSql, String query, List<ProblemTestCase> cases) {
        String trimmed = query == null ? "" : query.trim();
        String upper = trimmed.replaceAll("--[^\\r\\n]*", "").trim().toUpperCase(Locale.ROOT);
        if (!upper.startsWith("SELECT") && !upper.startsWith("WITH")) {
            return new ExecutionOutcome(false, "Only read-only SELECT queries are permitted.", 0, cases.size(), 0, 0, List.of());
        }

        String jdbcUrl = "jdbc:h2:mem:sc_" + UUID.randomUUID().toString().replace("-", "") + ";MODE=MySQL;DB_CLOSE_DELAY=-1";
        long start = System.currentTimeMillis();
        try (Connection conn = DriverManager.getConnection(jdbcUrl, "sa", "");
             Statement stmt = conn.createStatement()) {

            if (setupSql != null && !setupSql.isBlank()) {
                for (String sql : setupSql.split(";")) {
                    if (!sql.trim().isEmpty()) {
                        stmt.execute(sql.trim());
                    }
                }
            }

            StringBuilder out = new StringBuilder();
            try (ResultSet rs = stmt.executeQuery(trimmed.replaceAll(";+$", ""))) {
                int cols = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    if (out.length() > 0) out.append('\n');
                    for (int c = 1; c <= cols; c++) {
                        if (c > 1) out.append(',');
                        out.append(String.valueOf(rs.getObject(c)));
                    }
                }
            }
            long elapsed = System.currentTimeMillis() - start;
            String actual = normalizeOutput(out.toString());

            List<TestCaseRunDto> results = new ArrayList<>();
            int passed = 0;
            int idx = 1;
            for (ProblemTestCase tc : cases) {
                String expected = normalizeOutput(tc.getExpectedOutput());
                boolean ok = actual.equals(expected);
                if (ok) passed++;
                results.add(new TestCaseRunDto(idx++, tc.isSample(), ok, "SQL Dataset", expected, actual, null, elapsed));
            }
            int score = (int) Math.round((passed * 100.0) / cases.size());
            return new ExecutionOutcome(true, null, passed, cases.size(), score, elapsed, results);

        } catch (SQLException e) {
            long elapsed = System.currentTimeMillis() - start;
            return new ExecutionOutcome(false, e.getMessage(), 0, cases.size(), 0, elapsed, List.of());
        }
    }

    private ProcessRun runProcess(List<String> command, Path workDir, String stdinData, int timeoutSec) throws IOException {
        ProcessBuilder pb = new ProcessBuilder(command);
        pb.directory(workDir.toFile());
        pb.environment().put("PYTHONIOENCODING", "utf-8");

        long start = System.currentTimeMillis();
        Process proc = pb.start();

        if (stdinData != null) {
            try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(proc.getOutputStream(), StandardCharsets.UTF_8))) {
                writer.write(stdinData);
            } catch (IOException ignored) {
                // process may exit before consuming stdin
            }
        }

        StringBuilder stdout = new StringBuilder();
        StringBuilder stderr = new StringBuilder();

        Thread tOut = new Thread(() -> readStream(proc.getInputStream(), stdout));
        Thread tErr = new Thread(() -> readStream(proc.getErrorStream(), stderr));
        tOut.start();
        tErr.start();

        boolean finished;
        try {
            finished = proc.waitFor(timeoutSec, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            proc.destroyForcibly();
            finished = false;
        }

        if (!finished) {
            proc.destroyForcibly();
        }
        try {
            tOut.join(1000);
            tErr.join(1000);
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }

        long duration = System.currentTimeMillis() - start;
        int exit = finished ? proc.exitValue() : -1;
        return new ProcessRun(exit, !finished, stdout.toString(), stderr.toString(), duration);
    }

    private void readStream(InputStream is, StringBuilder target) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            char[] buf = new char[2048];
            int read;
            while ((read = br.read(buf)) != -1 && target.length() < 65_536) {
                target.append(buf, 0, read);
            }
        } catch (IOException ignored) {
        }
    }

    private String normalizeOutput(String s) {
        if (s == null) return "";
        return s.replace("\r\n", "\n").trim();
    }

    private String cleanOutput(String s) {
        String n = normalizeOutput(s);
        return n.length() > 2000 ? n.substring(0, 2000) + "..." : n;
    }

    private void deleteRecursively(Path dir) {
        if (dir == null) return;
        try {
            Files.walk(dir)
                    .sorted(Comparator.reverseOrder())
                    .forEach(p -> {
                        try { Files.deleteIfExists(p); } catch (IOException ignored) {}
                    });
        } catch (IOException ignored) {
        }
    }

    private record ProcessRun(int exitCode, boolean timedOut, String stdout, String stderr, long durationMs) {}
}
