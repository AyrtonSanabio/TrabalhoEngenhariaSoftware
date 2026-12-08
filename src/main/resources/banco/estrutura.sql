PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS clientes (
    cpf TEXT PRIMARY KEY,
    nome TEXT NOT NULL CHECK (trim(nome) <> ''),
    telefone TEXT,
    email TEXT,
    CHECK (length(cpf) = 11 AND cpf NOT GLOB '*[^0-9]*')
);

CREATE TABLE IF NOT EXISTS vendedores (
    codigo TEXT PRIMARY KEY,
    nome TEXT NOT NULL CHECK (trim(nome) <> ''),
    cpf TEXT NOT NULL UNIQUE,
    telefone TEXT,
    email TEXT,
    salario_fixo_centavos INTEGER NOT NULL DEFAULT 0 CHECK (salario_fixo_centavos >= 0),
    comissao_percentual NUMERIC NOT NULL DEFAULT 0 CHECK (comissao_percentual >= 0),
    ativo INTEGER NOT NULL DEFAULT 1 CHECK (ativo IN (0, 1)),
    -- So hash PBKDF2 com salt; nulo = cadastro antigo ainda sem senha.
    credencial TEXT CHECK (credencial IS NULL OR credencial LIKE 'pbkdf2-sha256$%'),
    CHECK (length(cpf) = 11 AND cpf NOT GLOB '*[^0-9]*')
);

-- Senha de entrada no sistema: uma para o administrador e uma unica,
-- compartilhada, para a area de vendedores. So hash PBKDF2 com salt.
CREATE TABLE IF NOT EXISTS acessos (
    perfil TEXT PRIMARY KEY CHECK (perfil IN ('GESTOR', 'VENDEDOR')),
    credencial TEXT NOT NULL CHECK (credencial LIKE 'pbkdf2-sha256$%')
);

CREATE TABLE IF NOT EXISTS veiculos (
    chassi TEXT PRIMARY KEY,
    placa TEXT UNIQUE,
    marca TEXT NOT NULL CHECK (trim(marca) <> ''),
    modelo TEXT NOT NULL CHECK (trim(modelo) <> ''),
    categoria TEXT NOT NULL,
    combustivel TEXT NOT NULL,
    cor TEXT NOT NULL CHECK (trim(cor) <> ''),
    ano_fabricacao INTEGER NOT NULL CHECK (ano_fabricacao >= 1900),
    ano_modelo INTEGER NOT NULL CHECK (ano_modelo >= 1900),
    quilometragem INTEGER NOT NULL DEFAULT 0 CHECK (quilometragem >= 0),
    valor_compra_centavos INTEGER NOT NULL CHECK (valor_compra_centavos >= 0),
    preco_anunciado_centavos INTEGER NOT NULL CHECK (preco_anunciado_centavos >= 0),
    situacao TEXT NOT NULL DEFAULT 'DISPONIVEL'
        CHECK (situacao IN ('DISPONIVEL', 'RESERVADO', 'VENDIDO', 'EM_MANUTENCAO')),
    data_entrada DATE NOT NULL,
    observacao TEXT
);

CREATE TABLE IF NOT EXISTS vendas (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    cliente_cpf TEXT NOT NULL,
    veiculo_chassi TEXT NOT NULL UNIQUE,
    vendedor_codigo TEXT NOT NULL,
    valor_venda_centavos INTEGER NOT NULL CHECK (valor_venda_centavos > 0),
    data_venda DATE NOT NULL,
    comissao_percentual NUMERIC NOT NULL CHECK (comissao_percentual >= 0),
    valor_comissao_centavos INTEGER NOT NULL CHECK (valor_comissao_centavos >= 0),
    FOREIGN KEY (cliente_cpf) REFERENCES clientes(cpf) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (veiculo_chassi) REFERENCES veiculos(chassi) ON UPDATE CASCADE ON DELETE RESTRICT,
    FOREIGN KEY (vendedor_codigo) REFERENCES vendedores(codigo) ON UPDATE CASCADE ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_veiculos_situacao ON veiculos(situacao);
CREATE INDEX IF NOT EXISTS idx_veiculos_marca ON veiculos(marca);
CREATE INDEX IF NOT EXISTS idx_vendas_data ON vendas(data_venda);
CREATE INDEX IF NOT EXISTS idx_vendas_cliente ON vendas(cliente_cpf);
CREATE INDEX IF NOT EXISTS idx_vendas_vendedor ON vendas(vendedor_codigo);

CREATE TRIGGER IF NOT EXISTS trg_venda_data_futura
BEFORE INSERT ON vendas
WHEN date(NEW.data_venda) > date('now')
BEGIN
    SELECT RAISE(ABORT, 'data da venda nao pode ser futura');
END;

CREATE TRIGGER IF NOT EXISTS trg_venda_vendedor_inativo
BEFORE INSERT ON vendas
WHEN (SELECT ativo FROM vendedores WHERE codigo = NEW.vendedor_codigo) <> 1
BEGIN
    SELECT RAISE(ABORT, 'vendedor inativo nao pode registrar venda');
END;
