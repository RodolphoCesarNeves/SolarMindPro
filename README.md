# SolarMind Pro

Aplicativo Android nativo para monitoramento fotovoltaico e auditoria de faturas brasileiras.

## Stack
- Kotlin, Jetpack Compose e Material 3
- Clean Architecture / MVVM
- Hilt, Retrofit e OkHttp
- Room e DataStore (dependências incluídas; DAOs e fluxo de persistência pendentes)
- FakeSolarRepository para demonstração offline

## Requisitos
- Android Studio compatível com Android Gradle Plugin 8.9.1
- JDK 17
- Android SDK 35

## Executar
1. Abra a pasta no Android Studio.
2. Aguarde a sincronização Gradle.
3. Execute em emulador ou dispositivo Android.
4. O dashboard inicia com dados demonstrativos.

## Estado desta base
Contém fundação de projeto, navegação Compose, dashboard demonstrativo, modelos energéticos, calculadora de fatura preliminar, interface Retrofit e interceptor para xsrf-token.

Ainda pendente antes de produção:
- Gradle Wrapper e pipeline CI;
- Room: entidades, DAOs, migrations e histórico;
- DataStore: tema, seleção de modo demo e preferências;
- Android Keystore para credenciais;
- fluxo real de autenticação Huawei e refresh/relogin em 405;
- validação de endpoints e DTOs contra catálogo Northbound da conta;
- telas editáveis de tarifas e faturas, simulador e gráficos completos;
- testes de integração, instrumentados e build Release.

## Huawei FusionSolar Northbound
A URL base varia por região/tenant. A interface de API nesta base é um esqueleto e deve ser comparada com a documentação Northbound liberada para a conta. Não comite credenciais, tokens ou arquivos de segredo.

## Atenção regulatória
A regra de GD II prevê 60% em 2026, 75% em 2027 e 90% em 2028 sobre a parcela indicada no art. 27. A partir de 2029 o tratamento depende do art. 17 e de regulamentação aplicável; o percentual 100% no código é apenas placeholder e não representa apuração definitiva. GD I depende de enquadramento comprovado no art. 26; GD III requer componentes adicionais. A calculadora é estimativa e não substitui a fatura nem a memória de cálculo da distribuidora.
