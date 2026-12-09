CREATE TABLE transaction_customer (
                                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      name VARCHAR(255) NOT NULL,
                                      old_balance DECIMAL(19, 4) NOT NULL,
                                      new_balance DECIMAL(19, 4) NOT NULL
);


CREATE TABLE transaction (
                             id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             step INT NOT NULL,
                             type VARCHAR(50) NOT NULL,
                             amount DECIMAL(19, 4) NOT NULL,
                             origin_id BIGINT NOT NULL,
                             recipient_id BIGINT NOT NULL,
                             is_fraud TINYINT(1) NOT NULL,
                             is_flagged_fraud TINYINT(1) NOT NULL,

                             CONSTRAINT fk_transaction_origin FOREIGN KEY (origin_id) REFERENCES transaction_customer(id),
                             CONSTRAINT fk_transaction_recipient FOREIGN KEY (recipient_id) REFERENCES transaction_customer(id)
);