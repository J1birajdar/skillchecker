-- Expand problem bank so every language (Java, Python, JavaScript, SQL) has 4 distinct challenges
INSERT INTO coding_problems (id, recruiter_id, title, language, difficulty, description, starter_code, setup_sql, is_system_default)
VALUES
(7, NULL, 'Alphanumeric Palindrome Check', 'Java', 'EASY',
'Read a single line of text. Considering only alphanumeric characters and ignoring case, print true if it is a palindrome, otherwise print false.',
'import java.util.*;

public class Solution {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String line = sc.hasNextLine() ? sc.nextLine() : "";
        // Print true or false
        
    }
}', NULL, TRUE),

(8, NULL, 'Missing Number in Sequence', 'Java', 'EASY',
'Line 1 contains integer N (1 <= N <= 100000). Line 2 contains N-1 distinct integers from 1 to N. Print the single missing integer.',
'import java.util.*;

public class Solution {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        // Read N-1 numbers and print the missing number from 1..N
        
    }
}', NULL, TRUE),

(9, NULL, 'Most Frequent Word', 'Python', 'EASY',
'Read a line of space-separated words. Convert words to lowercase and print the most frequent word. If there is a tie, print the lexicographically smallest word.',
'import sys

def solve():
    words = sys.stdin.read().lower().split()
    if not words:
        return
    # Print the most frequent word (tie-break alphabetically)
    

if __name__ == "__main__":
    solve()', NULL, TRUE),

(10, NULL, 'Merged Intervals Count', 'Python', 'MEDIUM',
'Line 1 contains integer N. Each of the next N lines contains two integers: start end. Merge all overlapping intervals and print the final number of intervals.',
'import sys

def solve():
    data = sys.stdin.read().split()
    if not data:
        return
    n = int(data[0])
    # Parse n intervals and print count after merging overlaps
    

if __name__ == "__main__":
    solve()', NULL, TRUE),

(11, NULL, 'Nested Array Sum', 'JavaScript', 'MEDIUM',
'Read a JSON array from stdin that may contain integers and nested arrays of arbitrary depth. Print the sum of all integers.',
'const fs = require("fs");
const raw = fs.readFileSync(0, "utf8").trim();
const arr = JSON.parse(raw || "[]");

// Print total sum of all numbers inside arr
', NULL, TRUE),

(12, NULL, 'Longest Word Length', 'JavaScript', 'EASY',
'Read a sentence from stdin. Extract alphanumeric words ([A-Za-z0-9]+) and print the length of the longest word (0 if none).',
'const fs = require("fs");
const text = fs.readFileSync(0, "utf8").trim();

// Print length of the longest word
', NULL, TRUE),

(13, NULL, 'Rotate Array Left', 'JavaScript', 'EASY',
'Line 1: integer K. Line 2: space-separated integers. Rotate the array left by K positions and print the elements separated by a single space.',
'const fs = require("fs");
const lines = fs.readFileSync(0, "utf8").trim().split(/\r?\n/);
const k = parseInt(lines[0], 10) || 0;
const nums = (lines[1] || "").trim().split(/\s+/).filter(Boolean);

// Print left-rotated elements separated by space
', NULL, TRUE),

(14, NULL, 'Customer Total Spend', 'SQL', 'MEDIUM',
'Given customers(id INT, name VARCHAR) and orders(id INT, customer_id INT, amount INT), write a SELECT query returning name and total_spent for customers with orders, ordered by total_spent DESC, name ASC.',
'-- Write a SELECT query returning name, total_spent
SELECT c.name, ...
FROM customers c
JOIN orders o ON c.id = o.customer_id
',
'CREATE TABLE customers (id INT, name VARCHAR(100));
CREATE TABLE orders (id INT, customer_id INT, amount INT);
INSERT INTO customers VALUES (1, ''Neha''), (2, ''Vikram''), (3, ''Sara'');
INSERT INTO orders VALUES (10, 1, 450), (11, 1, 550), (12, 2, 1200), (13, 3, 300);', TRUE),

(15, NULL, 'High-Value Products by Category', 'SQL', 'EASY',
'Given products(id INT, name VARCHAR, category VARCHAR, price INT), write a SELECT query returning category and product_count for products with price >= 500, ordered by product_count DESC, category ASC.',
'-- Write a SELECT query returning category, product_count
SELECT category, ...
FROM products
',
'CREATE TABLE products (id INT, name VARCHAR(100), category VARCHAR(100), price INT);
INSERT INTO products VALUES (1, ''Monitor'', ''Hardware'', 700);
INSERT INTO products VALUES (2, ''Keyboard'', ''Hardware'', 120);
INSERT INTO products VALUES (3, ''Laptop'', ''Hardware'', 1400);
INSERT INTO products VALUES (4, ''Desk'', ''Furniture'', 600);
INSERT INTO products VALUES (5, ''Lamp'', ''Furniture'', 80);', TRUE),

(16, NULL, 'Above Average Earners', 'SQL', 'MEDIUM',
'Given staff(id INT, name VARCHAR, salary INT), write a SELECT query returning name and salary for employees earning strictly above the company average salary, ordered by salary DESC, name ASC.',
'-- Write a SELECT query returning name, salary
SELECT name, salary
FROM staff
',
'CREATE TABLE staff (id INT, name VARCHAR(100), salary INT);
INSERT INTO staff VALUES (1, ''Aria'', 60000), (2, ''Dev'', 90000), (3, ''Kiran'', 110000), (4, ''Zoya'', 60000);', TRUE);

-- Test cases for Problem 7 (Java: Alphanumeric Palindrome Check)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(7, 'A man, a plan, a canal: Panama', 'true', TRUE, 1),
(7, 'race a car', 'false', TRUE, 2),
(7, 'No lemon, no melon', 'true', FALSE, 3),
(7, 'Java123', 'false', FALSE, 4);

-- Test cases for Problem 8 (Java: Missing Number in Sequence)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(8, '5
1 2 4 5', '3', TRUE, 1),
(8, '4
2 3 4', '1', TRUE, 2),
(8, '6
1 2 3 4 5', '6', FALSE, 3),
(8, '2
1', '2', FALSE, 4);

-- Test cases for Problem 9 (Python: Most Frequent Word)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(9, 'Java python java Go PYTHON java', 'java', TRUE, 1),
(9, 'apple banana banana apple', 'apple', TRUE, 2),
(9, 'code test build test code test', 'test', FALSE, 3),
(9, 'zeta alpha', 'alpha', FALSE, 4);

-- Test cases for Problem 10 (Python: Merged Intervals Count)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(10, '4
1 3
2 6
8 10
15 18', '3', TRUE, 1),
(10, '2
1 4
4 5', '1', TRUE, 2),
(10, '3
1 2
3 4
5 6', '3', FALSE, 3),
(10, '2
1 10
2 5', '1', FALSE, 4);

-- Test cases for Problem 11 (JavaScript: Nested Array Sum)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(11, '[1, [2, [3, 4]], 5]', '15', TRUE, 1),
(11, '[[10], -2, [3, [1]]]', '12', TRUE, 2),
(11, '[[], [0, [0]]]', '0', FALSE, 3),
(11, '[7, [8, 9], 10]', '34', FALSE, 4);

-- Test cases for Problem 12 (JavaScript: Longest Word Length)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(12, 'SkillChecker verifies coding skills!', '12', TRUE, 1),
(12, 'Java and Python', '6', TRUE, 2),
(12, '...', '0', FALSE, 3),
(12, 'ab12345 xyz', '7', FALSE, 4);

-- Test cases for Problem 13 (JavaScript: Rotate Array Left)
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(13, '2
1 2 3 4 5', '3 4 5 1 2', TRUE, 1),
(13, '7
10 20 30', '20 30 10', TRUE, 2),
(13, '0
4 5 6', '4 5 6', FALSE, 3),
(13, '1
99', '99', FALSE, 4);

-- Test cases for SQL Problems 14, 15, 16
INSERT INTO problem_test_cases (problem_id, input_data, expected_output, is_sample, sort_order) VALUES
(14, 'RUN_SQL', 'Vikram,1200
Neha,1000
Sara,300', TRUE, 1),
(15, 'RUN_SQL', 'Hardware,2
Furniture,1', TRUE, 1),
(16, 'RUN_SQL', 'Kiran,110000
Dev,90000', TRUE, 1);
