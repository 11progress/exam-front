-- 用户表
CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    real_name VARCHAR(20),
    student_no VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    created_at DATETIME
    );

-- 课程表
CREATE TABLE IF NOT EXISTS courses (
                                       id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                       name VARCHAR(255) NOT NULL,
    description TEXT,
    teacher_id BIGINT,
    FOREIGN KEY (teacher_id) REFERENCES users(id)
    );

-- 题目表（options/content/answer 用 TEXT 防止过长）
CREATE TABLE IF NOT EXISTS questions (
                                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                         content TEXT NOT NULL,
                                         type VARCHAR(30) NOT NULL,
    score INT NOT NULL,
    course_target INT NOT NULL,
    options TEXT,
    answer TEXT,
    course_id BIGINT,
    created_at DATETIME,
    FOREIGN KEY (course_id) REFERENCES courses(id)
    );

-- 试卷表
CREATE TABLE IF NOT EXISTS exams (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     title VARCHAR(255) NOT NULL,
    course_id BIGINT,
    teacher_id BIGINT,
    start_time DATETIME NOT NULL,
    end_time DATETIME NOT NULL,
    status VARCHAR(20),
    created_at DATETIME,
    FOREIGN KEY (course_id) REFERENCES courses(id),
    FOREIGN KEY (teacher_id) REFERENCES users(id)
    );

-- 试卷题目关联表
CREATE TABLE IF NOT EXISTS exam_questions (
                                              id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                              exam_id BIGINT,
                                              question_id BIGINT,
                                              sort_order INT,
                                              score INT,
                                              FOREIGN KEY (exam_id) REFERENCES exams(id),
    FOREIGN KEY (question_id) REFERENCES questions(id)
    );

-- 学生答题记录表
CREATE TABLE IF NOT EXISTS student_answers (
                                               id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                               exam_id BIGINT,
                                               student_id BIGINT,
                                               question_id BIGINT,
                                               answer_content TEXT,
                                               actual_score INT,
                                               ai_suggested_score INT,
                                               ai_analysis TEXT,
                                               teacher_confirmed TINYINT(1) DEFAULT 0,
    submitted_at DATETIME,
    FOREIGN KEY (exam_id) REFERENCES exams(id),
    FOREIGN KEY (student_id) REFERENCES users(id),
    FOREIGN KEY (question_id) REFERENCES questions(id)
    );