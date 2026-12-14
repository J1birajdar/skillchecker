package com.skillchecker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.skillchecker.dto.assessment.CodeSubmissionRequest;
import com.skillchecker.dto.auth.RegisterRequest;
import com.skillchecker.dto.employee.CreateEmployeeRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SkillCheckerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void fullRecruiterAndEmployeeMultiLanguageCodeVerificationFlow() throws Exception {
        // 1. Register recruiter
        RegisterRequest reg = new RegisterRequest("Jyoti HR", "hr@skillchecker.dev", "TechCorp", "Secret123!");
        MvcResult regRes = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(reg)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        String token = objectMapper.readTree(regRes.getResponse().getContentAsString()).get("token").asText();

        // 2. Add Employee 1 claiming Java, Python, JavaScript, SQL
        CreateEmployeeRequest empReq1 = new CreateEmployeeRequest(
                "Aarav Sharma",
                "aarav@techcorp.dev",
                "Backend Developer",
                "Platform Engineering",
                List.of("Java", "Python", "JavaScript", "SQL")
        );

        MvcResult assignRes1 = mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empReq1)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessCode").isNotEmpty())
                .andExpect(jsonPath("$.tasks.length()").value(4))
                .andReturn();

        JsonNode assessment1 = objectMapper.readTree(assignRes1.getResponse().getContentAsString());
        String accessCode = assessment1.get("accessCode").asText();

        Map<String, JsonNode> emp1Tasks = new HashMap<>();
        for (JsonNode t : assessment1.get("tasks")) {
            emp1Tasks.put(t.get("language").asText(), t);
        }

        // 3. Add Employee 2 with identical resume languages and verify EVERY language gets a DIFFERENT problem
        CreateEmployeeRequest empReq2 = new CreateEmployeeRequest(
                "Priya Verma",
                "priya@techcorp.dev",
                "Fullstack Developer",
                "Platform Engineering",
                List.of("Java", "Python", "JavaScript", "SQL")
        );

        MvcResult assignRes2 = mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empReq2)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tasks.length()").value(4))
                .andReturn();

        JsonNode assessment2 = objectMapper.readTree(assignRes2.getResponse().getContentAsString());
        assertThat(assessment2.get("accessCode").asText()).isNotEqualTo(accessCode);

        for (JsonNode t2 : assessment2.get("tasks")) {
            String lang = t2.get("language").asText();
            JsonNode t1 = emp1Tasks.get(lang);
            assertThat(t2.get("problemId").asLong())
                    .as("Employee 2 should receive a different %s problem than Employee 1", lang)
                    .isNotEqualTo(t1.get("problemId").asLong());
        }

        // 4. Employee 1 loads public assessment using access code
        mockMvc.perform(get("/api/public/assessments/" + accessCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeName").value("Aarav Sharma"))
                .andExpect(jsonPath("$.tasks.length()").value(4));

        // 5. Submit real solutions matching each assigned problem for Employee 1
        JsonNode javaTask = emp1Tasks.get("Java");
        String javaCode = javaSolutionFor(javaTask.get("problemTitle").asText());
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(javaTask.get("id").asLong(), javaCode))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compileSuccess").value(true))
                .andExpect(jsonPath("$.passedTests").value(4))
                .andExpect(jsonPath("$.score").value(100))
                .andExpect(jsonPath("$.verified").value(true));

        JsonNode pyTask = emp1Tasks.get("Python");
        String pyCode = pythonSolutionFor(pyTask.get("problemTitle").asText());
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(pyTask.get("id").asLong(), pyCode))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passedTests").value(4))
                .andExpect(jsonPath("$.verified").value(true));

        JsonNode jsTask = emp1Tasks.get("JavaScript");
        String jsCode = jsSolutionFor(jsTask.get("problemTitle").asText());
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(jsTask.get("id").asLong(), jsCode))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passedTests").value(4))
                .andExpect(jsonPath("$.verified").value(true));

        JsonNode sqlTask = emp1Tasks.get("SQL");
        String sqlCode = sqlSolutionFor(sqlTask.get("problemTitle").asText());
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(sqlTask.get("id").asLong(), sqlCode))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passedTests").value(1))
                .andExpect(jsonPath("$.verified").value(true))
                .andExpect(jsonPath("$.verdict").value("VERIFIED"))
                .andExpect(jsonPath("$.assessmentOverallScore").value(100))
                .andExpect(jsonPath("$.assessmentStatus").value("COMPLETED"));

        // 6. Recruiter dashboard reflects 2 employees & 1 verified
        mockMvc.perform(get("/api/dashboard/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEmployees").value(2))
                .andExpect(jsonPath("$.verifiedAssessments").value(1))
                .andExpect(jsonPath("$.averageScore").value(100.0));

        // 7. Compile error & unsafe SQL are caught gracefully
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/run")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(javaTask.get("id").asLong(), "public class Solution { broken syntax }"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compileSuccess").value(false))
                .andExpect(jsonPath("$.compileError").isNotEmpty())
                .andExpect(jsonPath("$.passedTests").value(0));

        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/run")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(sqlTask.get("id").asLong(), "DROP TABLE employees"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compileSuccess").value(false))
                .andExpect(jsonPath("$.compileError").value("Only read-only SELECT queries are permitted."));
    }

    private String javaSolutionFor(String title) {
        if (title.contains("Second Largest")) {
            return """
                    import java.util.*;
                    public class Solution {
                        public static void main(String[] args) {
                            Scanner sc = new Scanner(System.in);
                            if (!sc.hasNextInt()) return;
                            int n = sc.nextInt();
                            TreeSet<Integer> set = new TreeSet<>(Collections.reverseOrder());
                            for (int i = 0; i < n; i++) set.add(sc.nextInt());
                            if (set.size() < 2) System.out.println(-1);
                            else {
                                Iterator<Integer> it = set.iterator();
                                it.next();
                                System.out.println(it.next());
                            }
                        }
                    }
                    """;
        }
        if (title.contains("Brackets")) {
            return """
                    import java.util.*;
                    public class Solution {
                        public static void main(String[] args) {
                            Scanner sc = new Scanner(System.in);
                            String s = sc.hasNextLine() ? sc.nextLine().trim() : "";
                            Deque<Character> st = new ArrayDeque<>();
                            boolean ok = true;
                            for (char c : s.toCharArray()) {
                                if (c == '(' || c == '[' || c == '{') st.push(c);
                                else {
                                    if (st.isEmpty()) { ok = false; break; }
                                    char top = st.pop();
                                    if ((c == ')' && top != '(') || (c == ']' && top != '[') || (c == '}' && top != '{')) {
                                        ok = false; break;
                                    }
                                }
                            }
                            System.out.println(ok && st.isEmpty());
                        }
                    }
                    """;
        }
        if (title.contains("Palindrome")) {
            return """
                    import java.util.*;
                    public class Solution {
                        public static void main(String[] args) {
                            Scanner sc = new Scanner(System.in);
                            String line = sc.hasNextLine() ? sc.nextLine() : "";
                            StringBuilder sb = new StringBuilder();
                            for (char c : line.toCharArray()) {
                                if (Character.isLetterOrDigit(c)) sb.append(Character.toLowerCase(c));
                            }
                            String clean = sb.toString();
                            System.out.println(clean.equals(sb.reverse().toString()));
                        }
                    }
                    """;
        }
        return """
                import java.util.*;
                public class Solution {
                    public static void main(String[] args) {
                        Scanner sc = new Scanner(System.in);
                        if (!sc.hasNextInt()) return;
                        long n = sc.nextLong();
                        long expected = n * (n + 1) / 2;
                        long sum = 0;
                        for (int i = 0; i < n - 1; i++) sum += sc.nextLong();
                        System.out.println(expected - sum);
                    }
                }
                """;
    }

    private String pythonSolutionFor(String title) {
        if (title.contains("Non-Repeating")) {
            return """
                    import sys
                    from collections import Counter
                    s = sys.stdin.read().strip()
                    c = Counter(s)
                    ans = "NONE"
                    for ch in s:
                        if c[ch] == 1:
                            ans = ch
                            break
                    print(ans)
                    """;
        }
        if (title.contains("Anagram")) {
            return """
                    import sys
                    data = sys.stdin.read().split()
                    n = int(data[0])
                    words = data[1:1+n]
                    print(len({"".join(sorted(w)) for w in words}))
                    """;
        }
        if (title.contains("Frequent")) {
            return """
                    import sys
                    from collections import Counter
                    words = sys.stdin.read().lower().split()
                    counts = Counter(words)
                    best = min(counts.keys(), key=lambda w: (-counts[w], w))
                    print(best)
                    """;
        }
        return """
                import sys
                data = list(map(int, sys.stdin.read().split()))
                n = data[0]
                intervals = sorted((data[1 + 2*i], data[2 + 2*i]) for i in range(n))
                merged = []
                for s, e in intervals:
                    if not merged or s > merged[-1][1]:
                        merged.append([s, e])
                    else:
                        merged[-1][1] = max(merged[-1][1], e)
                print(len(merged))
                """;
    }

    private String jsSolutionFor(String title) {
        if (title.contains("Two Sum")) {
            return """
                    const fs = require("fs");
                    const lines = fs.readFileSync(0, "utf8").trim().split(/\\r?\\n/);
                    const target = parseInt(lines[0], 10);
                    const nums = (lines[1] || "").trim().split(/\\s+/).map(Number);
                    const seen = new Map();
                    let out = "-1";
                    for (let i = 0; i < nums.length; i++) {
                      const need = target - nums[i];
                      if (seen.has(need)) { out = seen.get(need) + " " + i; break; }
                      seen.set(nums[i], i);
                    }
                    console.log(out);
                    """;
        }
        if (title.contains("Nested")) {
            return """
                    const fs = require("fs");
                    const arr = JSON.parse(fs.readFileSync(0, "utf8").trim() || "[]");
                    const sum = (x) => Array.isArray(x) ? x.reduce((a, b) => a + sum(b), 0) : Number(x);
                    console.log(sum(arr));
                    """;
        }
        if (title.contains("Longest")) {
            return """
                    const fs = require("fs");
                    const text = fs.readFileSync(0, "utf8").trim();
                    const words = text.match(/[A-Za-z0-9]+/g) || [];
                    console.log(words.reduce((m, w) => Math.max(m, w.length), 0));
                    """;
        }
        return """
                const fs = require("fs");
                const lines = fs.readFileSync(0, "utf8").trim().split(/\\r?\\n/);
                const k = parseInt(lines[0], 10) || 0;
                const nums = (lines[1] || "").trim().split(/\\s+/).filter(Boolean);
                const r = nums.length ? ((k % nums.length) + nums.length) % nums.length : 0;
                console.log(nums.slice(r).concat(nums.slice(0, r)).join(" "));
                """;
    }

    private String sqlSolutionFor(String title) {
        if (title.contains("Department")) {
            return "SELECT department, MAX(salary) AS max_salary FROM employees GROUP BY department ORDER BY max_salary DESC, department ASC";
        }
        if (title.contains("Customer")) {
            return "SELECT c.name, SUM(o.amount) AS total_spent FROM customers c JOIN orders o ON c.id = o.customer_id GROUP BY c.id, c.name ORDER BY total_spent DESC, c.name ASC";
        }
        if (title.contains("Products")) {
            return "SELECT category, COUNT(*) AS product_count FROM products WHERE price >= 500 GROUP BY category ORDER BY product_count DESC, category ASC";
        }
        return "SELECT name, salary FROM staff WHERE salary > (SELECT AVG(salary) FROM staff) ORDER BY salary DESC, name ASC";
    }
}
