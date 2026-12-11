# PetCare Manager

## Status do Projeto
🚧 **Em desenvolvimento**

## Tecnologias Aplicadas
* **Java (JDK)** — Linguagem de programação orientada a objetos
* **Java Swing** — Desenvolvimento da interface gráfica desktop
* **MySQL & MySQL Workbench** — Modelagem e persistência em banco de dados relacional
* **JDBC (MySQL Connector/J)** — Integração e comunicação entre a aplicação Java e o banco de dados
* **Apache NetBeans** — Ambiente de desenvolvimento integrado (IDE)
* **Figma** — Prototipagem de interfaces (wireframes, UI e acessibilidade)
* **Git e GitHub** — Controle de versão e hospedagem de código-fonte

## Time de Desenvolvedores
* **Lucas Alves Garro Tomé** — Análise, Prototipagem UI/UX, Desenvolvimento Java e Banco de Dados

## Objetivo do Software
O **PetCare Manager** é um sistema desktop desenvolvido para informatizar e agilizar a gestão operacional de pet shops e serviços de banho e tosa. O software substitui controles manuais por uma plataforma centralizada que organiza o cadastro de tutores e seus animais de estimação, automatiza o cálculo de valores conforme o porte do pet e controla a fila de agendamentos com persistência real em banco de dados MySQL.

## Funcionalidades do Sistema (Requisitos)

### Requisitos Funcionais
* **Autenticação e Controle de Acesso:** Login integrado ao banco de dados com dois perfis de usuário (**Administrador**, com acesso total, e **Atendente**, com consulta de serviços em modo somente leitura).
* **RF01 — Gestão de Clientes:** Cadastro, consulta com filtro por nome/CPF, edição e exclusão de tutores.
* **RF02 — Gestão de Pets:** Cadastro, consulta, edição e exclusão de animais de estimação vinculados aos respectivos tutores.
* **RF03 — Gestão de Serviços:** Manutenção do catálogo de serviços (ex.: Banho Completo, Tosa Higiênica, Combo Banho + Tosa) e seus valores base.
* **RF04 — Gestão de Agendamentos:** Registro de novos atendimentos vinculando pet, serviço e data/hora, com atualização de status (*Agendado*, *Concluído* ou *Cancelado*).
* **RF05 — Filtro de Agenda:** Pesquisa dinâmica de agendamentos por nome do tutor, nome do pet e status do atendimento.

### Regras de Negócio Implementadas
* **RN01 — Vínculo Obrigatório e Integridade:** Todo pet deve estar vinculado a um cliente cadastrado; clientes com pets ativos e pets/serviços com agendamentos não podem ser excluídos.
* **RN02 — Classificação Automática de Porte:** Calculado em tempo real conforme o peso do animal (até 10 kg = Pequeno | 10,1 a 25 kg = Médio | acima de 25 kg = Grande).
* **RN03 — Precificação por Porte:** Acréscimo automático sobre o valor base do serviço no agendamento (Pequeno: 0% | Médio: +20% | Grande: +40%).
* **RN04 — Ciclo de Status:** Todo novo agendamento inicia automaticamente com o status *Agendado*.
* **RN05 — Validação de Campos Obrigatórios:** Bloqueio de cadastros incompletos (nome/CPF obrigatórios para clientes; peso maior que zero para pets) e controle de CPF duplicado.

## Estrutura do Banco de Dados
O script completo de criação e povoamento inicial do banco `petcare_db` está disponível em `database/petcare_db.sql`.
