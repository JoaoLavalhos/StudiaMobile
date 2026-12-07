# Studia

O **Studia** é um aplicativo Android para estudantes organizarem disciplinas, atividades, provas, trabalhos e prazos acadêmicos em um só lugar.

## Para quem

O aplicativo foi pensado para estudantes que precisam acompanhar matérias e datas de entrega de forma simples no celular.

## O que o app faz

- Cadastra disciplinas e impede nomes duplicados.
- Cadastra, edita e remove atividades de cada disciplina.
- Impede atividades com o mesmo título dentro da mesma disciplina.
- Aceita somente datas de entrega válidas e posteriores à data atual.
- Guarda disciplinas e atividades localmente com Room e SQLite.
- Relaciona atividades às disciplinas por chave estrangeira.
- Permite fotografar material de estudo usando a câmera do aparelho.
- Agenda notificações para lembrar os prazos das atividades.
- Guarda nome, e-mail e preferência de tema com DataStore.
- Possui tema claro e escuro.
- Mostra os próximos prazos na tela inicial.
- Consulta os próximos feriados nacionais pela BrasilAPI usando Retrofit.
- Trata carregamento, falta de internet e erros da API sem fechar o aplicativo.

## Telas

- **Início:** acesso ao app, resumo das disciplinas, próximos prazos, feriados e perfil.
- **Disciplinas:** cadastro das matérias, quantidade de atividades e próximo prazo de cada disciplina.
- **Detalhe da disciplina:** cadastro, edição e exclusão de atividades, com tipo, descrição, data e foto opcional.
- **Notificações:** compromissos organizados por prazo e permissão para receber avisos no Android 13 ou mais novo.
- **Perfil e configurações:** nome, e-mail, tema claro/escuro e opção de sair da sessão.

## Como rodar

1. Instale o Android Studio.
2. Clone este repositório ou baixe o projeto.
3. Abra a pasta do projeto no Android Studio e aguarde a sincronização do Gradle.
4. Escolha um emulador ou aparelho com Android 8.0 (API 26) ou mais novo.
5. Toque em **Run**.
6. Mantenha acesso à internet para a consulta de feriados.
7. No Android 13 ou mais novo, permita notificações para receber os avisos de prazo.

O arquivo `local.properties` não faz parte do repositório porque contém o caminho local do Android SDK. O Android Studio pode criá-lo para cada máquina ao configurar o projeto.

## Feito com

Kotlin, Jetpack Compose, Navigation Compose, Room, SQLite, DataStore, Retrofit, Gson e WorkManager.

## Autor

João Lavalhos · Programação para Dispositivos Móveis · ULBRA 2026/2
