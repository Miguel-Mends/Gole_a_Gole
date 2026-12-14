-- phpMyAdmin SQL Dump
-- version 5.2.3
-- https://www.phpmyadmin.net/
--
-- Host: 127.0.0.1
-- Tempo de geração: 14/12/2026 às 21:17
-- Versão do servidor: 10.11.19-MariaDB
-- Versão do PHP: 8.5.13

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Banco de dados: `goleagole`
--

-- --------------------------------------------------------

--
-- Estrutura para tabela `cerveja`
--

CREATE TABLE `cerveja` (
  `id` int(11) NOT NULL,
  `nome` varchar(100) NOT NULL,
  `estilo` varchar(80) DEFAULT NULL,
  `teor_alcoolico` double DEFAULT NULL,
  `ibu` int(11) DEFAULT NULL,
  `pais_origem` varchar(80) DEFAULT NULL,
  `fabricante` varchar(100) DEFAULT NULL,
  `caminho_imagem` varchar(255) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `cerveja`
--

INSERT INTO `cerveja` (`id`, `nome`, `estilo`, `teor_alcoolico`, `ibu`, `pais_origem`, `fabricante`, `caminho_imagem`) VALUES
(2, 'SKOL', 'LAGER', 4.5, 20, 'BRASIL', 'AMBEV', ''),
(3, 'HEINEIKEN', 'LARGER', 4.5, 20, '', 'HEINEIKEN', 'C:\\Users\\luism\\OneDrive\\Documentos\\GitHub\\Gole_a_Gole\\img\\heineken.png');

-- --------------------------------------------------------

--
-- Estrutura para tabela `degustacao`
--

CREATE TABLE `degustacao` (
  `id` int(11) NOT NULL,
  `usuario_id` int(11) NOT NULL,
  `cerveja_id` int(11) NOT NULL,
  `data_degustacao` date NOT NULL,
  `local_degustacao` varchar(150) DEFAULT NULL,
  `nota` double NOT NULL,
  `comentarios` text DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `degustacao`
--

INSERT INTO `degustacao` (`id`, `usuario_id`, `cerveja_id`, `data_degustacao`, `local_degustacao`, `nota`, `comentarios`) VALUES
(2, 1, 2, '2026-12-05', 'NIDUS', 5, 'me deu dor de barriga'),
(3, 2, 2, '2026-12-05', 'BAR DO ALEMAO', 4, 'fezes'),
(5, 2, 3, '2026-12-11', 'NIDUS', 8, 'top');

-- --------------------------------------------------------

--
-- Estrutura para tabela `usuario`
--

CREATE TABLE `usuario` (
  `id` int(11) NOT NULL,
  `nome` varchar(100) NOT NULL,
  `email` varchar(150) NOT NULL,
  `senha` varchar(255) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci;

--
-- Despejando dados para a tabela `usuario`
--

INSERT INTO `usuario` (`id`, `nome`, `email`, `senha`) VALUES
(1, 'Miguel', 'miguel@gmail.com', '1234'),
(2, 'luis', 'luis@gmail.com', '1234');

--
-- Índices para tabelas despejadas
--

--
-- Índices de tabela `cerveja`
--
ALTER TABLE `cerveja`
  ADD PRIMARY KEY (`id`);

--
-- Índices de tabela `degustacao`
--
ALTER TABLE `degustacao`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_degustacao_usuario` (`usuario_id`),
  ADD KEY `fk_degustacao_cerveja` (`cerveja_id`);

--
-- Índices de tabela `usuario`
--
ALTER TABLE `usuario`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `email` (`email`);

--
-- AUTO_INCREMENT para tabelas despejadas
--

--
-- AUTO_INCREMENT de tabela `cerveja`
--
ALTER TABLE `cerveja`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=4;

--
-- AUTO_INCREMENT de tabela `degustacao`
--
ALTER TABLE `degustacao`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- AUTO_INCREMENT de tabela `usuario`
--
ALTER TABLE `usuario`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- Restrições para tabelas despejadas
--

--
-- Restrições para tabelas `degustacao`
--
ALTER TABLE `degustacao`
  ADD CONSTRAINT `fk_degustacao_cerveja` FOREIGN KEY (`cerveja_id`) REFERENCES `cerveja` (`id`) ON DELETE CASCADE,
  ADD CONSTRAINT `fk_degustacao_usuario` FOREIGN KEY (`usuario_id`) REFERENCES `usuario` (`id`) ON DELETE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
