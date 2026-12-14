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

import java.util.List;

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

        // 2. Add employee claiming Java, Python, JavaScript, SQL on resume
        CreateEmployeeRequest empReq = new CreateEmployeeRequest(
                "Aarav Sharma",
                "aarav@techcorp.dev",
                "Backend Developer",
                "Platform Engineering",
                List.of("Java", "Python", "JavaScript", "SQL")
        );

        MvcResult assignRes = mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(empReq)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessCode").isNotEmpty())
                .andExpect(jsonPath("$.tasks.length()").value(4))
                .andReturn();

        JsonNode assessment = objectMapper.readTree(assignRes.getResponse().getContentAsString());
        String accessCode = assessment.get("accessCode").asText();
        long javaTaskId = 0, pyTaskId = 0, jsTaskId = 0, sqlTaskId = 0;
        String pyTitle = "";

        for (JsonNode t : assessment.get("tasks")) {
            switch (t.get("language").asText()) {
                case "Java" -> javaTaskId = t.get("id").asLong();
                case "Python" -> {
                    pyTaskId = t.get("id").asLong();
                    pyTitle = t.get("problemTitle").asText();
                }
                case "JavaScript" -> jsTaskId = t.get("id").asLong();
                case "SQL" -> sqlTaskId = t.get("id").asLong();
            }
        }
        assertThat(javaTaskId).isPositive();
        assertThat(pyTaskId).isPositive();
        assertThat(jsTaskId).isPositive();
        assertThat(sqlTaskId).isPositive();

        // 3. Employee loads public assessment using access code
        mockMvc.perform(get("/api/public/assessments/" + accessCode))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.employeeName").value("Aarav Sharma"))
                .andExpect(jsonPath("$.tasks.length()").value(4));

        // 4. Submit real Java solution (Second Largest Unique Number)
        String javaCode = """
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
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(javaTaskId, javaCode))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compileSuccess").value(true))
                .andExpect(jsonPath("$.passedTests").value(4))
                .andExpect(jsonPath("$.score").value(100))
                .andExpect(jsonPath("$.verified").value(true));

        // 5. Submit real Python solution matching assigned problem
        String pyCode = pyTitle.contains("Anagram")
                ? """
                  import sys
                  data = sys.stdin.read().split()
                  n = int(data[0])
                  words = data[1:1+n]
                  print(len({"".join(sorted(w)) for w in words}))
                  """
                : """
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
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(pyTaskId, pyCode))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passedTests").value(4))
                .andExpect(jsonPath("$.verified").value(true));

        // 6. Submit real JavaScript solution (Two Sum Indices)
        String jsCode = """
                const fs = require("fs");
                const lines = fs.readFileSync(0, "utf8").trim().split(/\\r?\\n/);
                const target = parseInt(lines[0], 10);
                const nums = (lines[1] || "").trim().split(/\\s+/).map(Number);
                const seen = new Map();
                let out = "-1";
                for (let i = 0; i < nums.length; i++) {
                  const need = target - nums[i];
                  if (seen.has(need)) {
                    out = seen.get(need) + " " + i;
                    break;
                  }
                  seen.set(nums[i], i);
                }
                console.log(out);
                """;
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(jsTaskId, jsCode))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passedTests").value(4))
                .andExpect(jsonPath("$.verified").value(true));

        // 7. Submit real SQL solution (Top Department Salaries)
        String sqlCode = """
                SELECT department, MAX(salary) AS max_salary
                FROM employees
                GROUP BY department
                ORDER BY max_salary DESC, department ASC
                """;
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/submit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(sqlTaskId, sqlCode))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.passedTests").value(1))
                .andExpect(jsonPath("$.verified").value(true))
                .andExpect(jsonPath("$.verdict").value("VERIFIED"))
                .andExpect(jsonPath("$.assessmentOverallScore").value(100))
                .andExpect(jsonPath("$.assessmentStatus").value("COMPLETED"));

        // 8. Recruiter dashboard reflects verified employee
        mockMvc.perform(get("/api/dashboard/stats")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEmployees").value(1))
                .andExpect(jsonPath("$.verifiedAssessments").value(1))
                .andExpect(jsonPath("$.averageScore").value(100.0));

        // 9. Compile error & unsafe SQL are caught gracefully
        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/run")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(javaTaskId, "public class Solution { broken syntax }"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compileSuccess").value(false))
                .andExpect(jsonPath("$.compileError").isNotEmpty())
                .andExpect(jsonPath("$.passedTests").value(0));

        mockMvc.perform(post("/api/public/assessments/" + accessCode + "/run")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CodeSubmissionRequest(sqlTaskId, "DROP TABLE employees"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.compileSuccess").value(false))
                .andExpect(jsonPath("$.compileError").value("Only read-only SELECT queries are permitted."));
    }
}
