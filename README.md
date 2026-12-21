<div align="center">

<img width="100%" alt="Compila-Ai" src="https://capsule-render.vercel.app/api?type=rounded&color=0:172554,55:3730A3,100:0F766E&height=155&text=Compila-Ai&fontColor=FFFFFF&fontSize=56&fontAlignY=50">

# 🎓 Gestão de Editais e Projetos Acadêmicos

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![JUnit](https://img.shields.io/badge/JUnit-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white)
![Git](https://img.shields.io/badge/Git-F05032?style=for-the-badge&logo=git&logoColor=white)

![GitHub Issues](https://img.shields.io/github/issues/vilmar-classes-tads/Compila-Ai?style=flat-square&color=6366f1)
![GitHub Pull Requests](https://img.shields.io/github/issues-pr/vilmar-classes-tads/Compila-Ai?style=flat-square&color=14b8a6)
![GitHub Contributors](https://img.shields.io/github/contributors/vilmar-classes-tads/Compila-Ai?style=flat-square&color=6366f1)
![GitHub Last Commit](https://img.shields.io/github/last-commit/vilmar-classes-tads/Compila-Ai?style=flat-square&color=14b8a6)

[📚 Wiki](https://github.com/vilmar-classes-tads/Compila-Ai/wiki) •
[📊 Matriz de cobertura](https://github.com/vilmar-classes-tads/Compila-Ai/wiki/Matriz-de-Cobertura) •
[📋 Issues](https://github.com/vilmar-classes-tads/Compila-Ai/issues) •
[🔀 Pull Requests](https://github.com/vilmar-classes-tads/Compila-Ai/pulls) •
[⚙️ Actions](https://github.com/vilmar-classes-tads/Compila-Ai/actions) •
[📦 Releases](https://github.com/vilmar-classes-tads/Compila-Ai/releases)

</div>

---

## 📖 Sobre o Projeto

O **Compila-Ai** é um projeto acadêmico desenvolvido por estudantes do curso de Análise e Desenvolvimento de Sistemas do Instituto Federal de Pernambuco (IFPE), na disciplina de Gerência de Configuração e Testes.

O sistema tem como objetivo auxiliar no gerenciamento de editais e projetos acadêmicos, permitindo o cadastro de usuários, a submissão de projetos, o gerenciamento de participantes e o acompanhamento administrativo das propostas.

Durante o desenvolvimento, são aplicadas práticas de engenharia de software relacionadas ao controle de versão, gerenciamento de configuração, testes de software, integração contínua e conteinerização.

---

## 📑 Sumário

- [Funcionalidades](#-funcionalidades)
- [Tecnologias utilizadas](#-tecnologias-utilizadas)
- [Execução do projeto](#-execução-do-projeto)
- [Testes de software](#-testes-de-software)
- [Integração contínua](#-integração-contínua)
- [Estratégia de branching](#-estratégia-de-branching)
- [Versionamento](#-versionamento)
- [Equipe](#-equipe)

---

## 🚀 Funcionalidades

As principais funcionalidades previstas para o sistema estão organizadas nas seguintes issues.

| Issue | Funcionalidade | Descrição |
| :---: | :--- | :--- |
| [#1](https://github.com/vilmar-classes-tads/Compila-Ai/issues/1) | Cadastro de usuários | Cadastro e validação dos dados dos usuários. |
| [#2](https://github.com/vilmar-classes-tads/Compila-Ai/issues/2) | Gerenciamento de editais | Cadastro, edição, listagem e validação de editais. |
| [#3](https://github.com/vilmar-classes-tads/Compila-Ai/issues/3) | Submissão de projetos | Criação, edição de rascunhos e submissão de propostas. |
| [#4](https://github.com/vilmar-classes-tads/Compila-Ai/issues/4) | Gerenciamento de membros | Inclusão e remoção de participantes e gerenciamento de planos de trabalho. |
| [#5](https://github.com/vilmar-classes-tads/Compila-Ai/issues/5) | Listagem administrativa | Consulta de projetos, aplicação de filtros e controle de acesso. |

---

## 🛠️ Tecnologias Utilizadas

| Tecnologia | Finalidade |
| :--- | :--- |
| ☕ Java 17 | Linguagem de programação do projeto. |
| 📦 Apache Maven | Gerenciamento de dependências e build. |
| 🧪 JUnit Jupiter | Implementação e execução de testes automatizados. |
| 🐳 Docker | Conteinerização da aplicação. |
| ⚙️ GitHub Actions | Automação dos processos de integração contínua. |
| 🌱 Git | Controle de versão do código-fonte. |
| 🐙 GitHub | Hospedagem do repositório e colaboração da equipe. |
| 📚 GitHub Wiki | Documentação dos casos de teste. |

---

## 💻 Execução do Projeto

### Pré-requisitos

Antes de iniciar, certifique-se de possuir as seguintes ferramentas instaladas.

- [Java JDK 17](https://adoptium.net/)
- [Apache Maven](https://maven.apache.org/)
- [Git](https://git-scm.com/)
- [Docker](https://www.docker.com/) para execução em container.

### 1. Clonar o repositório

```bash
git clone https://github.com/vilmar-classes-tads/Compila-Ai.git
```

### 2. Acessar o diretório do projeto

```bash
cd Compila-Ai
```

### 3. Compilar e empacotar o projeto

```bash
mvn clean package
```

### 4. Executar a aplicação

```bash
java -jar target/compila-ai-1.0-SNAPSHOT.jar
```

### 🐳 Executando com Docker

Após gerar o arquivo JAR com o Maven, construa a imagem Docker.

```bash
docker build -t compila-ai .
```

Execute o container.

```bash
docker run --rm -it compila-ai
```

---

## 🧪 Testes de Software

A documentação dos casos de teste está na [Wiki do projeto](https://github.com/vilmar-classes-tads/Compila-Ai/wiki): cada cenário tem página própria (`CT-001` a `CT-040`), com índices por funcionalidade e a [matriz de cobertura](https://github.com/vilmar-classes-tads/Compila-Ai/wiki/Matriz-de-Cobertura).

**40 casos · 77 execuções previstas · 5 funcionalidades**

| Funcionalidade | Issue | Casos | Documentação |
| :--- | :---: | ---: | :--- |
| Cadastro de usuários | [#1](https://github.com/vilmar-classes-tads/Compila-Ai/issues/1) | 7 | [CT-001 a CT-007](https://github.com/vilmar-classes-tads/Compila-Ai/wiki/CT-Cadastro-de-Usuarios) |
| Gerenciamento de editais | [#2](https://github.com/vilmar-classes-tads/Compila-Ai/issues/2) | 8 | [CT-008 a CT-015](https://github.com/vilmar-classes-tads/Compila-Ai/wiki/CT-Gerenciamento-de-Editais) |
| Submissão de projetos | [#3](https://github.com/vilmar-classes-tads/Compila-Ai/issues/3) | 10 | [CT-016 a CT-025](https://github.com/vilmar-classes-tads/Compila-Ai/wiki/CT-Submissao-de-Projetos) |
| Membros e planos de trabalho | [#4](https://github.com/vilmar-classes-tads/Compila-Ai/issues/4) | 6 | [CT-026 a CT-031](https://github.com/vilmar-classes-tads/Compila-Ai/wiki/CT-Gerenciamento-de-Membros) |
| Listagem administrativa | [#5](https://github.com/vilmar-classes-tads/Compila-Ai/issues/5) | 9 | [CT-032 a CT-040](https://github.com/vilmar-classes-tads/Compila-Ai/wiki/CT-Listagem-de-Projetos) |

### Técnicas de Teste

<details>
<summary><strong>📌 Partição de Equivalência (PE)</strong></summary>

A Partição de Equivalência consiste em dividir os dados de entrada em classes válidas e inválidas, permitindo reduzir a quantidade de testes redundantes.

Exemplo aplicado ao limite de planos de trabalho.

| Classe | Quantidade de planos | Resultado esperado |
| :--- | :---: | :---: |
| Válida | 0 a 4 | Aceitar |
| Inválida | Acima de 4 | Rejeitar |

</details>

<details>
<summary><strong>📌 Análise de Valor Limite (AVL)</strong></summary>

A Análise de Valor Limite verifica o comportamento do sistema nos valores próximos aos limites estabelecidos pelas regras de negócio.

Exemplo aplicado ao limite máximo de quatro planos de trabalho.

| Quantidade pretendida | Condição | Resultado esperado |
| :---: | :--- | :---: |
| 3 | Abaixo do limite | ✅ Aceitar |
| 4 | Limite máximo | ✅ Aceitar |
| 5 | Acima do limite | ❌ Rejeitar |

</details>

### Executando os testes automatizados

```bash
mvn clean test
```

Os relatórios gerados pelo Maven Surefire podem ser encontrados no diretório `target/surefire-reports/`.

---

## ⚙️ Integração Contínua

O projeto utiliza o **GitHub Actions** para automatizar etapas de compilação e execução de testes, auxiliando a equipe na identificação de falhas durante o desenvolvimento.

### Fluxo de integração contínua

```mermaid
flowchart TD
    A[Push ou Pull Request] --> B[GitHub Actions]
    B --> C[Configuração do Java 17]
    C --> D[Compilação com Maven]
    D --> E[Execução dos testes]
    E --> F{Testes aprovados?}
    F -->|Sim| G[Build aprovado]
    F -->|Não| H[Build reprovado]
    H --> I[Correção das falhas]
    I --> A

    style A fill:#4338ca,color:#fff,stroke:#6366f1
    style B fill:#4338ca,color:#fff,stroke:#6366f1
    style G fill:#15803d,color:#fff,stroke:#22c55e
    style H fill:#b91c1c,color:#fff,stroke:#ef4444
```

🔗 [Acompanhar execuções do GitHub Actions](https://github.com/vilmar-classes-tads/Compila-Ai/actions)

---

## 🌿 Estratégia de Branching

A equipe adotou o **Git Flow** como estratégia de gerenciamento de branches do projeto.

Essa estratégia permite separar o desenvolvimento de funcionalidades, a preparação de versões e as correções emergenciais, proporcionando maior organização e controle sobre as entregas.

### Estrutura das branches

| Branch | Finalidade |
| :--- | :--- |
| 🟢 `main` | Armazena as versões estáveis do projeto. |
| 🔵 `develop` | Integra as funcionalidades em desenvolvimento. |
| 🟣 `feature/*` | Desenvolvimento de novas funcionalidades. |
| 🟠 `release/*` | Preparação de novas versões. |
| 🔴 `hotfix/*` | Correções emergenciais em versões estáveis. |

### Fluxo de desenvolvimento

```mermaid
flowchart TD
    A[develop] --> B[feature/nova-funcionalidade]
    B --> C[Pull Request]
    C --> D[Revisão e testes]
    D --> E[Integração em develop]
    E --> F[release/nova-versao]
    F --> G[main]
    F --> H[develop]
    G --> I[hotfix/correcao]
    I --> J[main]
    I --> H

    style A fill:#2563eb,color:#fff
    style B fill:#7c3aed,color:#fff
    style E fill:#2563eb,color:#fff
    style F fill:#d97706,color:#fff
    style G fill:#15803d,color:#fff
    style H fill:#2563eb,color:#fff
    style I fill:#dc2626,color:#fff
    style J fill:#15803d,color:#fff
```

### Como contribuir

1. Selecione uma issue disponível.
2. Crie uma branch a partir da `develop`.
3. Implemente as alterações necessárias.
4. Execute os testes do projeto.
5. Realize o commit das alterações.
6. Abra um Pull Request para a `develop`.
7. Aguarde a revisão e aprovação da equipe.

---

## 📦 Versionamento

O histórico de alterações do projeto é mantido no arquivo [CHANGELOG.md](CHANGELOG.md).

As versões publicadas utilizam tags para facilitar a identificação e o acompanhamento das entregas.

| Recurso | Acesso |
| :--- | :--- |
| Histórico de alterações | [Changelog](CHANGELOG.md) |
| Versões publicadas | [Releases](https://github.com/vilmar-classes-tads/Compila-Ai/releases) |
| Tags do projeto | [Tags](https://github.com/vilmar-classes-tads/Compila-Ai/tags) |

---

## 👥 Equipe

Conheça os colaboradores responsáveis pelo desenvolvimento do Compila-Ai.

<div align="center">

<a href="https://github.com/vilmar-classes-tads/Compila-Ai/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=vilmar-classes-tads/Compila-Ai" alt="Colaboradores do projeto">
</a>

</div>

---

<div align="center">

### Instituto Federal de Pernambuco — IFPE

**Análise e Desenvolvimento de Sistemas**

Gerência de Configuração e Testes • 2026.1

Desenvolvido pela equipe **Compila-Ai**.

[⬆ Voltar ao início](#)

<img width="100%" src="https://capsule-render.vercel.app/api?type=waving&color=0:172554,55:3730A3,100:0F766E&height=100&section=footer">

</div>
