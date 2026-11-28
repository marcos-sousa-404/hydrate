# Hydrate

Entrega referente à **AV2** da disciplina de **Códigos de Alta Performance - Mobile**. O projeto consiste em um aplicativo Android para registrar o consumo de água e acompanhar uma meta diária, desenvolvido em Kotlin com Jetpack Compose e armazenamento local em SQLite.

## Funcionalidades

- Configuração da meta diária, com valor inicial de 2.000 ml.
- Registro rápido de 150, 250 e 500 ml ou de uma quantidade personalizada.
- Acompanhamento do total consumido, percentual da meta e quantidade restante.
- Histórico agrupado por data, com horário e total de cada dia.
- Edição da quantidade e exclusão de registros.

Cada registro aceita de 1 a 2.000 ml, e a meta diária pode ser definida de 1 a 10.000 ml. Esses são limites de entrada do aplicativo, não recomendações de consumo. O total registrado no dia pode ultrapassar a meta.

## Telas do Aplicativo

| Início | Histórico | Meta diária |
| --- | --- | --- |
| <img src="docs/images/inicio.jpg" alt="Tela inicial com o progresso diário" width="240"> | <img src="docs/images/historico.jpg" alt="Histórico de consumo" width="240"> | <img src="docs/images/meta-diaria.jpg" alt="Diálogo para alterar a meta diária" width="240"> |

| Quantidade personalizada | Edição de consumo | Exclusão de registro |
| --- | --- | --- |
| <img src="docs/images/registrar-consumo.jpg" alt="Diálogo para registrar uma quantidade personalizada" width="240"> | <img src="docs/images/editar-consumo.jpg" alt="Diálogo para editar um consumo" width="240"> | <img src="docs/images/excluir-registro.jpg" alt="Confirmação de exclusão de um registro" width="240"> |

## Tecnologias Utilizadas

- **Linguagem e interface:** Kotlin, Jetpack Compose e Material 3.
- **Armazenamento:** Room sobre SQLite e SharedPreferences.
- **Estado e processamento assíncrono:** ViewModel, Coroutines e Flow.
- **Navegação:** Navigation Compose.

## Estrutura do Projeto

```text
app/src/main/java/com/marcossousa/hydrate/
├── MainActivity.kt
├── data/
│   ├── WaterIntake.kt
│   ├── WaterIntakeDao.kt
│   ├── AppDatabase.kt
│   └── WaterRepository.kt
├── viewmodel/
│   ├── WaterViewModel.kt
│   └── WaterUiState.kt
└── ui/
    ├── HydrateApp.kt
    ├── screens/
    ├── components/
    └── theme/
```

A pasta `data` contém o acesso aos dados, `viewmodel` concentra o estado e os cálculos, e `ui` contém as telas e os componentes. A `MainActivity` inicializa as dependências e carrega a interface.

## Pré-requisitos

- Android Studio compatível com Android Gradle Plugin 9.3.3.
- Android SDK 37 instalado.
- JDK 25 para o Gradle, conforme configurado em `gradle/gradle-daemon-jvm.properties`.
- Emulador ou dispositivo com Android 7.0 (API 24) ou superior.

## Como Executar

1. Abra a pasta raiz do projeto no Android Studio.
2. Aguarde a sincronização do Gradle e o download das dependências.
3. Selecione o módulo `app` e um emulador ou dispositivo conectado.
4. Clique em **Run** para instalar e abrir o aplicativo.

O arquivo `local.properties` é específico de cada computador e deve apontar para o SDK Android instalado na máquina.

Para gerar o APK pelo terminal no Windows, execute na raiz do projeto:

```powershell
.\gradlew.bat assembleDebug
```

O arquivo será gerado em `app/build/outputs/apk/debug/app-debug.apk`.

## Armazenamento dos Dados

Os consumos são salvos na tabela `water_intakes` de um banco SQLite local, acessado pelo Room. Cada registro contém identificador, quantidade em mililitros e data e horário. A meta diária é salva em SharedPreferences. Os dados permanecem disponíveis após fechar e reabrir o aplicativo.

As operações de banco usam funções `suspend` e Coroutines para não bloquear a interface. O Flow informa alterações nos registros e atualiza os totais nas telas. O histórico usa `LazyColumn` para exibir a lista conforme os itens ficam visíveis.

O progresso considera a data local do dispositivo. Ao mudar o dia, os registros anteriores continuam no histórico e deixam de participar do total de hoje.

## Créditos

O ícone WaterDrop é do [Google Material Design Icons](https://github.com/google/material-design-icons/blob/master/src/social/water_drop/materialicons/24px.svg), com adaptações para o launcher. A licença Apache 2.0 está disponível em [licenses/material-design-icons-LICENSE.txt](licenses/material-design-icons-LICENSE.txt).
