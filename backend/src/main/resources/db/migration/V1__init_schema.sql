CREATE TABLE recruiters (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL UNIQUE,
    company_name VARCHAR(150) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE coding_problems (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id BIGINT NULL,
    title VARCHAR(180) NOT NULL,
    language VARCHAR(40) NOT NULL,
    difficulty VARCHAR(32) NOT NULL,
    description TEXT NOT NULL,
    starter_code LONGTEXT NOT NULL,
    setup_sql LONGTEXT NULL,
    is_system_default BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_problem_recruiter FOREIGN KEY (recruiter_id) REFERENCES recruiters(id) ON DELETE CASCADE
);

CREATE TABLE problem_test_cases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    problem_id BIGINT NOT NULL,
    input_data TEXT NOT NULL,
    expected_output TEXT NOT NULL,
    is_sample BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INT NOT NULL DEFAULT 0,
    CONSTRAINT fk_tc_problem FOREIGN KEY (problem_id) REFERENCES coding_problems(id) ON DELETE CASCADE
);

CREATE TABLE employees (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id BIGINT NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(190) NOT NULL,
    role_title VARCHAR(120) NOT NULL,
    department VARCHAR(120) NULL,
    resume_languages VARCHAR(500) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_emp_recruiter FOREIGN KEY (recruiter_id) REFERENCES recruiters(id) ON DELETE CASCADE,
    CONSTRAINT uq_recruiter_emp_email UNIQUE (recruiter_id, email)
);

CREATE TABLE assessments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    recruiter_id BIGINT NOT NULL,
    employee_id BIGINT NOT NULL,
    access_code VARCHAR(64) NOT NULL UNIQUE,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    overall_score INT NOT NULL DEFAULT 0,
    verdict VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT fk_assess_recruiter FOREIGN KEY (recruiter_id) REFERENCES recruiters(id) ON DELETE CASCADE,
    CONSTRAINT fk_assess_emp FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE
);

CREATE TABLE assessment_tasks (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    assessment_id BIGINT NOT NULL,
    problem_id BIGINT NOT NULL,
    language VARCHAR(40) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    best_score INT NOT NULL DEFAULT 0,
    passed_tests INT NOT NULL DEFAULT 0,
    total_tests INT NOT NULL DEFAULT 0,
    verified BOOLEAN NOT NULL DEFAULT FALSE,
    latest_code LONGTEXT NULL,
    last_feedback TEXT NULL,
    submitted_at TIMESTAMP NULL,
    CONSTRAINT fk_task_assess FOREIGN KEY (assessment_id) REFERENCES assessments(id) ON DELETE CASCADE,
    CONSTRAINT fk_task_problem FOREIGN KEY (problem_id) REFERENCES coding_problems(id) ON DELETE RESTRICT
);

CREATE TABLE submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    task_id BIGINT NOT NULL,
    language VARCHAR(40) NOT NULL,
    source_code LONGTEXT NOT NULL,
    passed_tests INT NOT NULL,
    total_tests INT NOT NULL,
    score INT NOT NULL,
    compile_error TEXT NULL,
    execution_time_ms BIGINT NOT NULL DEFAULT 0,
    submitted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sub_task FOREIGN KEY (task_id) REFERENCES assessment_tasks(id) ON DELETE CASCADE
);

CREATE INDEX idx_problems_lang ON coding_problems(language);
CREATE INDEX idx_employees_recruiter ON employees(recruiter_id);
CREATE INDEX idx_assessments_recruiter ON assessments(recruiter_id, created_at DESC);
CREATE INDEX idx_tasks_assessment ON assessment_tasks(assessment_id);
