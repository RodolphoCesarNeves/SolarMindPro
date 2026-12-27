# SolarMind Pro

Aplicativo Android nativo para monitoramento fotovoltaico residencial e auditoria financeira de faturas de energia no Brasil, com integração planejada para Huawei FusionSolar Northbound.

## Objetivos do produto

- Monitorar geração fotovoltaica, potência instantânea, consumo da rede e energia injetada.
- Apresentar histórico diário/mensal/anual e indicadores de saúde do inversor.
- Manter saldo de créditos e histórico energético local.
- Cadastrar faturas e tarifas da distribuidora para estimar compensação, Fio B, impostos, custo de disponibilidade e economia.
- Permitir modo demonstração offline para explorar a interface sem credenciais Huawei.

## Stack e versões-base

- Kotlin, Android Gradle Plugin 8.9.1, JDK 17 e Android SDK 35.
- Jetpack Compose + Material 3 para interface.
- Clean Architecture com MVVM e StateFlow.
- Hilt para injeção de dependência.
- Retrofit + OkHttp para comunicação HTTP.
- Room para snapshots, histórico mensal, faturas e configuração tarifária.
- Preferences DataStore para modo demonstração, tema e estação selecionada.
- Coroutines/Flow para operações assíncronas e observação de dados.
- JUnit e MockK para testes.

## Arquitetura

```text
app/src/main/java/br/com/solarmind/pro/
├── core/
│   └── preferences/       # DataStore: tema, modo demo e usina selecionada
├── data/
│   ├── local/             # Room entities, DAO e database
│   ├── remote/            # FusionSolarApi, DTOs e sessão xsrf-token
│   └── repository/        # Contratos e repositório demonstrativo
├── di/                    # Módulos Hilt e providers
├── domain/
│   ├── model/             # Modelos puros de energia e faturamento
│   └── usecase/           # EnergyBillingCalculatorUseCase
└── presentation/
    ├── theme/             # Paletas Light/Dark e Material 3
    └── SolarMindApp.kt    # Navegação e telas Compose
```

### Responsabilidades

- **Presentation:** telas Compose, navegação inferior e ViewModels; não deve conter regras tarifárias.
- **Domain:** modelos independentes de Android, regras de cálculo e casos de uso.
- **Data:** repositórios, conversão DTO/entidade e acesso a dados locais/remotos.
- **Core:** preferências, rede e recursos transversais.
- **DI:** composição das implementações por Hilt.

## Fluxo funcional

1. No primeiro acesso, o modo demonstração deve estar habilitado para apresentar dados fictícios.
2. O dashboard observa o repositório e apresenta potência, geração, economia e créditos.
3. A tela de análises consulta histórico local e, quando conectado, dados temporais Huawei.
4. O usuário informa dados da fatura, geração, injeção, consumo da rede e saldo anterior.
5. O caso de uso calcula autoconsumo simultâneo, compensação, saldo remanescente, Fio B estimado, piso de disponibilidade, tributos parametrizados e economia estimada.
6. A configuração permite selecionar classe regulatória, tarifas, impostos, bandeira, CIP e tipo de ligação.
7. Ao ativar a integração, o repositório remoto consulta a usina e atualiza o histórico local; a aplicação deve continuar mostrando o último dado salvo offline.

## Telas previstas

- **Início:** estado da usina, gauge de potência, geração diária/mensal, economia, créditos e fluxo de energia.
- **Análises:** gráficos de geração/consumo/injeção, evolução do saldo e comparativos por período.
- **Fatura & Fio B:** cadastro mensal, memória de cálculo, tributos e simulações de cenários.
- **Configurações:** endpoint, credenciais Northbound, teste de conexão, modo demonstração, tarifas e tema.

## Persistência local

Room contém tabelas para:
- snapshot mais recente da usina;
- histórico mensal de geração, consumo, injeção e saldo;
- faturas mensais cadastradas e resultados estimados;
- configuração tarifária.

DataStore contém preferências não transacionais:
- modo demonstração;
- preferência de tema;
- código da usina selecionada.

Credenciais e tokens não devem ser armazenados em texto puro no DataStore, banco Room ou Git. A integração de produção deve usar Android Keystore e política de expiração/limpeza de sessão.

## Huawei FusionSolar Northbound

A interface Retrofit atual é um ponto de partida, não uma garantia de compatibilidade com todos os tenants. A Huawei disponibiliza endpoints, payloads, paginação e cabeçalhos conforme região e versão habilitada na conta. Antes de ativar em produção:

1. Solicitar/ativar usuário e permissões Northbound no portal FusionSolar.
2. Confirmar URL regional e catálogo de API autorizado.
3. Validar nomes de campos, envelope de resposta e payload de cada endpoint.
4. Implementar login, captura do cabeçalho `xsrf-token`, logout e novo login em sessão expirada/HTTP 405.
5. Associar estação/dispositivos e mapear KPIs conforme documentação do tenant.
6. Nunca registrar senha, systemCode, token ou respostas com dados sensíveis nos logs.

## Motor financeiro e limites regulatórios

O `EnergyBillingCalculatorUseCase` é isolado e testável. As fórmulas atuais são uma estimativa de referência e não reproduzem integralmente a memória de cálculo de toda distribuidora.

A regra de transição GD II considerada no exemplo é 15% (2023), 30% (2024), 45% (2025), 60% (2026), 75% (2027) e 90% (2028) sobre a parcela legalmente definida. A partir de 2029, o tratamento deve seguir o art. 17 e regulamentação aplicável; qualquer percentual fixo genérico é apenas placeholder. GD I depende de comprovação dos requisitos legais do art. 26. GD III requer componentes adicionais. ICMS, PIS/COFINS, isenções, base de cálculo, bandeiras e custo de disponibilidade variam conforme legislação e distribuidora.

Antes de usar o valor estimado como conferência de cobrança, cadastrar tarifas oficiais vigentes e comparar o resultado com faturas reais revisadas.

## Build, testes e APK

O workflow `.github/workflows/android-ci.yml` executa:
- configuração do JDK 17 e Android SDK 35;
- testes unitários `:app:testDebugUnitTest`;
- compilação `:app:assembleDebug`;
- publicação do APK Debug como artifact do GitHub Actions.

Para compilar localmente com Gradle 8.11.1:

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

APK esperado: `app/build/outputs/apk/debug/app-debug.apk`.

## Estado atual e próximos marcos

A branch atual adiciona entidades/DAO/Database Room, preferências DataStore e o `RoomSolarRepository`, que persiste o snapshot e o histórico mensal demonstrativo e restaura esses dados por Flow. O repositório Room está conectado ao binding Hilt e inicializa o banco com dados demonstrativos quando ainda não existe snapshot. A fonte Huawei real ainda não está conectada: o refresh atual grava a amostra demonstrativa, portanto o selo de modo real não representa uma sessão autenticada.

Pendências antes de produção:
- implementar repositório remoto Huawei e sincronização offline com política de atualização/expiração;
- conectar a alternância Demo/Real a uma fonte real autenticada, sem apresentar dados demonstrativos como telemetria real;
- formulário real de fatura/tarifas e memória de cálculo detalhada;
- gráficos donut, barras agrupadas, tooltips e banco de créditos;
- integração Huawei autenticada e validada no tenant real;
- testes instrumentados, cobertura de regras tarifárias e build Release assinado.

## Segurança

Não commitar `local.properties`, keystores, senhas, tokens, systemCode, arquivos de configuração privados ou chaves de API. Usar GitHub Actions Secrets somente para valores necessários em CI e nunca imprimir segredos nos logs.
