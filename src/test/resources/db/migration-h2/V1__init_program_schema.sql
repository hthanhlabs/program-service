CREATE TABLE programs (
                          id UUID PRIMARY KEY,
                          code VARCHAR(20) NOT NULL UNIQUE,
                          name VARCHAR(200) NOT NULL,
                          admission_year INTEGER NOT NULL,
                          quota INTEGER NOT NULL,
                          benchmark_score NUMERIC(5,2),
                          status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
                          created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
                          updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_programs_admission_year ON programs(admission_year);
CREATE INDEX idx_programs_status ON programs(status);