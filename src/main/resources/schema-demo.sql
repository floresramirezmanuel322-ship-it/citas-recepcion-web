CREATE TABLE recepcionistas (
    id BIGINT PRIMARY KEY,
    usuario_id BIGINT NOT NULL,
    nombres VARCHAR(100) NOT NULL,
    apellidos VARCHAR(100) NOT NULL,
    dni VARCHAR(15) NOT NULL,
    telefono VARCHAR(15),
    turno VARCHAR(10) NOT NULL
);
