-- Seed real coding challenges across Java, Python, JavaScript, and SQL
INSERT INTO coding_problems (id, recruiter_id, title, language, difficulty, description, starter_code, setup_sql, is_system_default)
VALUES
(1, NULL, 'Second Largest Unique Number', 'Java', 'EASY',
'Read an integer N on the first line, followed by N space-separated integers on the second line. Print the second largest distinct integer. If fewer than 2 distinct integers exist, print -1.',
'import java.util.*;

public class Solution {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        // Read n integers and print the second largest unique value (or -1)
        
    }
}', NULL, TRUE),

(2, NULL, 'Balanced Brackets Validator', 'Java', 'MEDIUM',
'Read a single string containing only brackets (), [], {}. Print true if the brackets are validly balanced and properly nested, otherwise print false.',
'import java.util.*;

public class Solution {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.hasNextLine() ? sc.nextLine().trim() : "";
        // Print true or false
        
    }
}', NULL, TRUE),

(3, NULL, 'First Non-Repeating Character', 'Python', 'EASY',
'Read a single string from standard input. Print the first character that appears exactly once (case-sensitive). If all characters repeat or the string is empty, print NONE.',
'import sys

def solve():
    s = sys.stdin.read().strip()
    # Print the first non-repeating character or NONE
    

if __name__ == "__main__":
    solve()', NULL, TRUE),

(4, NULL, 'Group Anagrams Count', 'Python', 'MEDIUM',
'Read integer N on the first line, followed by N space-separated lowercase words on the second line. Print the number of distinct anagram groups.',
'import sys

def solve():
    data = sys.stdin.read().split()
    if not data:
        return
    n = int(data[0])
    words = data[1:1+n]
    # Print number of anagram groups
    

if __name__ == "__main__":
    solve()', NULL, TRUE),

(5, NULL, 'Two Sum Indices', 'JavaScript', 'EASY',
'Input line 1: target integer T. Input line 2: space-separated integers. Print the 0-based indices i j (with i < j) of the two numbers that add up to T, separated by a single space. Print -1 if no pair exists.',
'const fs = require("fs");
const lines = fs.readFileSync(0, "utf8").trim().split(/\r?\n/);
const target = parseInt(lines[0], 10);
const nums = (lines[1] || "").trim().split(/\s+/).map(Number);

// Print "i j" or "-1"
', NULL, TRUE),

(6, NULL, 'Top Department Salaries', 'SQL', 'EASY',
'Given table employees(id INT, name VARCHAR, department VARCHAR, salary INT), write a SELECT query returning department and max_salary ordered by max_salary DESC, department ASC.',
'-- Write a SELECT query returning department, max_salary
SELECT department, ...
FROM employees
',
'CREATE TABLE employees (id INT, name VARCHAR(100), department VARCHAR(100), salary INT);
INSERT INTO employees VALUES (1, ''Asha'', ''Engineering'', 95000);
INSERT INTO employees VALUES (2, ''Rohan'', ''Engineering'', 110000);
INSERT INTO employees VALUES (3, ''Meera'', ''Design'', 85000);
INSERT INTO employees VALUES (4, ''Kabir'', ''Marketing'', 72000);', TRUE);

-- Test cases for Problem 1 (Java: Second Largest Unique Number)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(1, '5
10 40 20 40 30', '30', TRUE, 1),
(1, '3
7 7 7', '-1', TRUE, 2),
(1, '4
-5 -1 -3 -1', '-3', FALSE, 3),
(1, '1
42', '-1', FALSE, 4);

-- Test cases for Problem 2 (Java: Balanced Brackets Validator)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(2, '({[]})', 'true', TRUE, 1),
(2, '([)]', 'false', TRUE, 2),
(2, '((()))[]{}', 'true', FALSE, 3),
(2, '({[', 'false', FALSE, 4);

-- Test cases for Problem 3 (Python: First Non-Repeating Character)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(3, 'swiss', 'w', TRUE, 1),
(3, 'aabbcc', 'NONE', TRUE, 2),
(3, 'CodeChecker', 'o', FALSE, 3),
(3, 'xxyz', 'y', FALSE, 4);

-- Test cases for Problem 4 (Python: Group Anagrams Count)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(4, '6
eat tea tan ate nat bat', '3', TRUE, 1),
(4, '3
abc bca cab', '1', TRUE, 2),
(4, '4
dog cat bird fish', '4', FALSE, 3),
(4, '1
solo', '1', FALSE, 4);

-- Test cases for Problem 5 (JavaScript: Two Sum Indices)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(5, '9
2 7 11 15', '0 1', TRUE, 1),
(5, '6
3 2 4', '1 2', TRUE, 2),
(5, '10
1 2 3 4', '-1', FALSE, 3),
(5, '0
-3 4 3 90', '0 2', FALSE, 4);

-- Test case for Problem 6 (SQL: Top Department Salaries)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(6, 'RUN_SQL', 'Engineering,110000
Design,85000
Marketing,72000', TRUE, 1);
