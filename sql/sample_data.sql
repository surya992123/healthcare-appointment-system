

USE healthcare_db;

INSERT INTO doctor
(name, specialty, phone, email, experience_years, consultation_fee)
VALUES
    ('Dr. Asha Rao','GENERAL','9000000001','asha@clinic.com',10,300),
    ('Dr. Vikram Shah','CARDIOLOGY','9000000002','vikram@clinic.com',15,800),
    ('Dr. Meena Iyer','PAEDIATRICS','9000000003','meena@clinic.com',8,500),
    ('Dr. Rahul Nair','ORTHOPAEDICS','9000000004','rahul@clinic.com',12,700),
    ('Dr. Sana Khan','GENERAL','9000000005','sana@clinic.com',6,300);

INSERT INTO patient
(name, age, gender, phone, email, priority_type)
VALUES
    ('Ravi Kumar',34,'Male','9111111111','ravi@mail.com','NORMAL'),
    ('Lakshmi Devi',68,'Female','9111111112','lakshmi@mail.com','SENIOR'),
    ('Arun Patel',28,'Male','9111111113','arun@mail.com','NORMAL'),
    ('Neha Singh',45,'Female','9111111114','neha@mail.com','NORMAL'),
    ('Baby Aryan',3,'Male','9111111115','parent@mail.com','NORMAL');
