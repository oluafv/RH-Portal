-- Comandos INSERT para criacao das tabelas
CREATE SEQUENCE dept_seq
    START WITH 10
    INCREMENT BY 10
    NOCACHE;

CREATE SEQUENCE emp_seq
    START WITH 1000
    INCREMENT BY 1
    NOCACHE;

CREATE TABLE departments(
    dept_id NUMBER PRIMARY KEY,
    dept_name VARCHAR2(100) NOT NULL UNIQUE,
    location VARCHAR2(100) NOT NULL
);

CREATE TABLE employees(
    emp_id NUMBER PRIMARY KEY,
    full_name VARCHAR2(120) NOT NULL,
    email VARCHAR2(150) NOT NULL UNIQUE,
    salary NUMBER(10, 2) NOT NULL CONSTRAINT chk_salary CHECK(salary > 0),
    hire_date DATE DEFAULT SYSDATE NOT NULL,
    dept_id NUMBER REFERENCES departments(dept_id)
);

-- Comandos de INSERT para tabela departments
INSERT INTO departments (dept_id, dept_name, location) VALUES (dept_seq.nextval, 'Engenharia', 'São Paulo');
INSERT INTO departments (dept_id, dept_name, location) VALUES (dept_seq.nextval, 'Financeiro', 'Rio de Janeiro');
INSERT INTO departments (dept_id, dept_name, location) VALUES (dept_seq.nextval, 'RH', 'Belo Horizonte');

-- Comandos de INSERT para tabela employee
INSERT INTO employees (emp_id, full_name, email, salary, dept_id) VALUES (emp_seq.nextval, 'Pedro Lopes da Silva', 'pedrolopes@email.com', 4500, 10);
INSERT INTO employees (emp_id, full_name, email, salary, dept_id) VALUES (emp_seq.nextval, 'Vanessa Matuza', 'vanessamatuza@email.com', 6000, 20);
INSERT INTO employees (emp_id, full_name, email, salary, dept_id) VALUES (emp_seq.nextval, 'Linda Araujo', 'lindaaraujo@email.com', 3500, 10);
INSERT INTO employees (emp_id, full_name, email, salary, dept_id) VALUES (emp_seq.nextval, 'Kleber Boston', 'kleberboston@email.com', 8000, 10);

COMMIT;

-- Criacao da procedure give_dept_raise para aumento de salario
CREATE OR REPLACE PROCEDURE give_dept_raise (
    p_dept_id IN NUMBER,
    p_percent IN NUMBER,
    p_rows_updated OUT NUMBER
) AS
BEGIN
    UPDATE employees SET salary = ROUND(salary * (1 + p_percent /100), 2) WHERE dept_id = p_dept_id;
    p_rows_updated := SQL%ROWCOUNT;
    commit;
EXCEPTION
        WHEN OTHERS THEN
            ROLLBACK;
            RAISE;
END;
/


