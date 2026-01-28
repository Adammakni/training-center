CREATE TABLE IF NOT EXISTS users (
                                     id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                     username VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    first_name VARCHAR(100),
    last_name VARCHAR(100),
    enabled BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS user_roles (
                                          user_id BIGINT NOT NULL,
                                          roles VARCHAR(50) NOT NULL,
    PRIMARY KEY (user_id, roles),
    CONSTRAINT fk_user_roles_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS specialities (
                                            id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                            code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT
    );

CREATE TABLE IF NOT EXISTS student_groups (
                                              id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                              code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    capacity INT
    );

CREATE TABLE IF NOT EXISTS students (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        matricule VARCHAR(50) UNIQUE NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    enrollment_date DATE,
    speciality_id BIGINT,
    group_id BIGINT,
    user_id BIGINT UNIQUE,
    CONSTRAINT fk_students_speciality FOREIGN KEY (speciality_id) REFERENCES specialities(id),
    CONSTRAINT fk_students_group FOREIGN KEY (group_id) REFERENCES student_groups(id),
    CONSTRAINT fk_students_user FOREIGN KEY (user_id) REFERENCES users(id)
    );

CREATE TABLE IF NOT EXISTS trainers (
                                        id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                        first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    speciality VARCHAR(100) NOT NULL,
    user_id BIGINT UNIQUE,
    CONSTRAINT fk_trainers_user FOREIGN KEY (user_id) REFERENCES users(id)
    );

CREATE TABLE IF NOT EXISTS academic_sessions (
                                                 id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                                 code VARCHAR(50) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    start_date DATE,
    end_date DATE,
    status VARCHAR(50) DEFAULT 'PLANNING'
    );

CREATE TABLE IF NOT EXISTS courses (
                                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                       code VARCHAR(50) UNIQUE NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    credit_hours INT,
    trainer_id BIGINT NOT NULL,
    session_id BIGINT,
    CONSTRAINT fk_courses_trainer FOREIGN KEY (trainer_id) REFERENCES trainers(id),
    CONSTRAINT fk_courses_session FOREIGN KEY (session_id) REFERENCES academic_sessions(id)
    );

CREATE TABLE IF NOT EXISTS enrollment (
                                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                          student_id BIGINT NOT NULL,
                                          course_id BIGINT NOT NULL,
                                          enrollment_date DATE NOT NULL,
                                          withdrawal_date DATE,
                                          status VARCHAR(50) DEFAULT 'ACTIVE',
    CONSTRAINT unique_enrollment UNIQUE (student_id, course_id),
    CONSTRAINT fk_enrollment_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_enrollment_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS course_group (
                                            course_id BIGINT NOT NULL,
                                            group_id BIGINT NOT NULL,
                                            PRIMARY KEY (course_id, group_id),
    CONSTRAINT fk_course_group_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE,
    CONSTRAINT fk_course_group_group FOREIGN KEY (group_id) REFERENCES student_groups(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS grades (
                                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                      student_id BIGINT NOT NULL,
                                      course_id BIGINT NOT NULL,
                                      grade_value DOUBLE NOT NULL,
                                      assessment VARCHAR(100),
    graded_date DATE,
    CONSTRAINT fk_grades_student FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
    CONSTRAINT fk_grades_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS course_sessions (
                                               id BIGINT PRIMARY KEY AUTO_INCREMENT,
                                               course_id BIGINT NOT NULL,
                                               start_time TIMESTAMP NOT NULL,
                                               end_time TIMESTAMP NOT NULL,
                                               room VARCHAR(50) NOT NULL,
    topic VARCHAR(200),
    status VARCHAR(50) DEFAULT 'SCHEDULED',
    CONSTRAINT fk_course_sessions_course FOREIGN KEY (course_id) REFERENCES courses(id) ON DELETE CASCADE
    );

-- Indexes
CREATE INDEX idx_student_user ON students(user_id);
CREATE INDEX idx_trainer_user ON trainers(user_id);
CREATE INDEX idx_enrollment_student ON enrollment(student_id);
CREATE INDEX idx_enrollment_course ON enrollment(course_id);
CREATE INDEX idx_grade_student ON grades(student_id);
CREATE INDEX idx_grade_course ON grades(course_id);
CREATE INDEX idx_course_trainer ON courses(trainer_id);
CREATE INDEX idx_course_session ON courses(session_id);
