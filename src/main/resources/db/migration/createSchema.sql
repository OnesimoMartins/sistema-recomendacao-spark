CREATE TABLE model_metrics
(
    id         SERIAL PRIMARY KEY,
    accuracy   DOUBLE PRECISION,
    precision  DOUBLE PRECISION,
    recall     DOUBLE PRECISION,
    created_at TIMESTAMP DEFAULT now()
);
CREATE TABLE predictions
(
    id        SERIAL PRIMARY KEY,
    real      INT,
    predicted INT
);
CREATE TABLE feature_importance
(
    feature    VARCHAR(100),
    importance DOUBLE PRECISION
);

