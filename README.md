# SolarMind Pro

Aplicativo Android nativo para monitoramento fotovoltaico residencial e auditoria financeira de faturas de energia no Brasil, com integração planejada para Huawei FusionSolar Northbound.

## Objetivos do produto

- Monitorar geração fotovoltaica, potência instantânea, consumo da rede e energia injetada.
- Apresentar histórico diário/mensal/anual e indicadores de saúde do inversor.
- Manter saldo de créditos e histórico energético local.
- Cadastrar faturas e tarifas da distribuidora para estimar compensação, Fio B, impostos, custo de disponibilidade e economia.
- Permitir modo demonstração offline para explorar a interface sem credenciais Huawei.

## Stack e arquitetura

- Kotlin, Android Gradle Plugin 8.9.1, JDK 17 e Android SDK 35.
- Jetpack Compose + Material 3, MVVM/StateFlow e Hilt.
- Room para snapshots, histórico diário e mensal, faturas e configuração tarifária.
- Preferences DataStore para preferências; Retrofit/OkHttp para integração remota.
- Clean Architecture: apresentação, domínio, dados, core e injeção de dependência.
- JUnit, MockK e Coroutines Test para testes.

## Fluxo atual

1. O dashboard observa exclusivamente snapshots persistidos no Room; sem leitura real, apresenta estado vazio e não inventa métricas.
2. O histórico de análises só exibe registros persistidos. Não há preenchimento automático de séries mensais fictícias.
3. A integração local com o inversor Huawei ainda não está habilitada; a tela informa essa limitação sem simular conexão.
4. O motor de faturamento calcula autoconsumo, compensação limitada ao consumo da rede, créditos remanescentes, Fio B estimado, piso de disponibilidade, tributos parametrizados e economia estimada.
5. As validações do motor rejeitam valores não finitos/negativos, injeção maior que geração, alíquotas fora de 0–100% e valores fixos inválidos.

## Motor financeiro e limites regulatórios

O `EnergyBillingCalculatorUseCase` é isolado e testável. As fórmulas atuais são uma estimativa de referência e não reproduzem integralmente a memória de cálculo de toda distribuidora.

A regra de transição GD II considerada no exemplo é 15% (2023), 30% (2024), 45% (2025), 60% (2026), 75% (2027) e 90% (2028) sobre a parcela legalmente definida. A partir de 2029, o tratamento deve seguir o art. 17 e regulamentação aplicável; qualquer percentual fixo genérico é apenas placeholder. GD I depende de comprovação dos requisitos legais do art. 26. GD III requer componentes adicionais. ICMS, PIS/COFINS, isenções, base de cálculo, bandeiras e custo de disponibilidade variam conforme legislação e distribuidora.

Antes de usar o valor estimado como conferência de cobrança, cadastrar tarifas oficiais vigentes e comparar o resultado com faturas reais revisadas.

## Huawei FusionSolar Northbound

A API Retrofit atual é um ponto de partida, não uma garantia de compatibilidade com todos os tenants. URL regional, endpoints, payloads, paginação e cabeçalhos dependem da versão e das permissões habilitadas na conta. Antes de produção, validar o catálogo Northbound do tenant, implementar login/XSRF/logout e tratar expiração de sessão. Credenciais e tokens devem ficar protegidos pelo Android Keystore e nunca em texto puro no Git, Room, DataStore ou logs.

## Persistência

Room contém tabelas para snapshot, histórico diário, histórico mensal, faturas e configuração tarifária. A tabela diária registra data, origem (INVERTER_LOCAL, MANUAL ou ENERGISA_PDF), geração, injeção, consumo da rede opcional e horário de captura. A migração 1→2 preserva os dados existentes e cria índice único por data e origem. O repositório de produção não cria nem substitui dados por demonstrações: sem uma leitura persistida, retorna estado vazio. O refresh informa que a fonte Huawei local ainda não foi configurada.

## Build, testes e APK

O workflow `.github/workflows/android-ci.yml` executa `:app:testDebugUnitTest`, `:app:assembleDebug` e publica o APK Debug como artifact do GitHub Actions. O APK local esperado é `app/build/outputs/apk/debug/app-debug.apk`.

## Estado e próximos marcos

Concluído: persistência Room, validação defensiva do motor de cálculo, ícone adaptativo SolarMind Pro e remoção do preenchimento automático com dados demonstrativos no fluxo de produção.

Pendente: formulário de faturas/tarifas conectado ao Room, memória de cálculo detalhada na UI, integração Huawei autenticada e validada no tenant real, gráficos históricos avançados, testes instrumentados e build Release assinado.

Não commitar `local.properties`, keystores, senhas, tokens, systemCode ou chaves privadas.
