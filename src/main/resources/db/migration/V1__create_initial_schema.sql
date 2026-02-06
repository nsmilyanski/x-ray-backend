-- Initial Database Schema for X-Ray Classification Platform

-- Users table
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    email VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255),
    role VARCHAR(50) NOT NULL DEFAULT 'technician',
    keycloak_id VARCHAR(255),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    active BOOLEAN DEFAULT TRUE
);

-- Analysis results table
CREATE TABLE analysis_results (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    type VARCHAR(50) NOT NULL DEFAULT 'chest',
    image_url VARCHAR(500),
    image_name VARCHAR(255) NOT NULL,
    confidence DECIMAL(5,4),
    status VARCHAR(50) NOT NULL DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    user_id BIGINT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Predictions table (for multi-label classification results)
CREATE TABLE predictions (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    analysis_result_id BIGINT NOT NULL,
    label VARCHAR(100) NOT NULL,
    confidence DECIMAL(5,4) NOT NULL,
    description TEXT,
    severity VARCHAR(50),
    FOREIGN KEY (analysis_result_id) REFERENCES analysis_results(id) ON DELETE CASCADE
);

-- Indexes for better performance
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_keycloak_id ON users(keycloak_id);
CREATE INDEX idx_analysis_results_user_id ON analysis_results(user_id);
CREATE INDEX idx_analysis_results_type ON analysis_results(type);
CREATE INDEX idx_analysis_results_status ON analysis_results(status);
CREATE INDEX idx_analysis_results_created_at ON analysis_results(created_at);
CREATE INDEX idx_predictions_analysis_result_id ON predictions(analysis_result_id);
CREATE INDEX idx_predictions_label ON predictions(label);

-- Insert default admin user for development
INSERT INTO users (email, name, password_hash, role, active) VALUES 
('admin@xray-platform.com', 'System Administrator', '$2a$12$rNjKqyPOYQzSqKYfgwgD6eBoKzNJu8XGWfCKkYzNJQZXbQ2ZQVq.S', 'admin', true);

-- Insert sample users for testing
INSERT INTO users (email, name, password_hash, role, active) VALUES 
('doctor@hospital.com', 'Dr. John Smith', '$2a$12$rNjKqyPOYQzSqKYfgwgD6eBoKzNJu8XGWfCKkYzNJQZXbQ2ZQVq.S', 'doctor', true),
('radiologist@hospital.com', 'Dr. Sarah Johnson', '$2a$12$rNjKqyPOYQzSqKYfgwgD6eBoKzNJu8XGWfCKkYzNJQZXbQ2ZQVq.S', 'radiologist', true),
('tech@hospital.com', 'Mike Wilson', '$2a$12$rNjKqyPOYQzSqKYfgwgD6eBoKzNJu8XGWfCKkYzNJQZXbQ2ZQVq.S', 'technician', true);