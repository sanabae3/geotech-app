CREATE TABLE user (
                      id INT AUTO_INCREMENT PRIMARY KEY,
                      firstname VARCHAR(50) NOT NULL,
                      lastname VARCHAR(50) NOT NULL,
                      contactnumber VARCHAR(20),
                      email VARCHAR(255) NOT NULL UNIQUE,
                      password VARCHAR(60) NOT NULL,
                      role VARCHAR(20) NOT NULL,
                      status VARCHAR(20) NOT NULL,
                      refreshtoken VARCHAR(512) UNIQUE NULL,
                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL,
                      updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP NOT NULL ON UPDATE CURRENT_TIMESTAMP
);