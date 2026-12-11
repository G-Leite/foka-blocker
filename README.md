# Foka Blocker

Aplicativo de produtividade para Windows que bloqueia sites escolhidos por você, ajudando a evitar distrações.

## Como funciona

- Você adiciona os domínios à lista, salva localmente em SQLite.
- Ao ligar, o app grava os domínios no arquivo `hosts` do Windows, apontando-os para um endereço inválido.
- Só o trecho entre os marcadores do Foka é alterado, com backup antes.
- Ao desligar ou fechar o app, o trecho é removido.
- Se o app parar de forma inesperada, um processo vigia tenta remover o bloqueio e avisa. Se não conseguir, a limpeza ocorre na próxima abertura.

**Requer permissão de administrador.**

## Limitações

- Bloqueia o domínio e o `www`, não todos os subdomínios.
- VPN ou proxy podem contornar o bloqueio.
- Pode ser preciso reiniciar o navegador.

## Versões

| Item | Versão |
|---|---|
| Foka Blocker | 0.1.0 |
| Sistema | Windows 32 e 64 bits |
| JDK | Liberica 21 Full (x86 32 bits) |
| Interface | JavaFX (incluído no JDK) |
| SQLite JDBC | 3.53.2.1 |
| JUnit | 5.13.4 |
| Build | Maven |
| Instalador | jpackage + WiX 3.14 |

## DNS e arquivo hosts

O DNS traduz um nome (como `youtube.com`) em um endereço IP. Antes de consultar o servidor DNS, o Windows verifica o arquivo `hosts`. O Foka usa essa ordem: aponta o site para `0.0.0.0` no `hosts`, sem alterar o DNS configurado no computador. Depois, limpa o cache com `ipconfig /flushdns`.

### Por que não trocar o servidor DNS?

Um DNS público comum não aceita uma lista pessoal de bloqueio. Seria preciso rodar um servidor DNS dentro do app ou depender de um serviço externo com filtro.

| Critério | Arquivo hosts (escolhido) | Troca de DNS |
|---|---|---|
| Complexidade | Editar um arquivo de texto | Criar um servidor DNS ou integrar um serviço |
| Internet e terceiros | Não depende | Um serviço externo exige ambos |
| Privacidade | Nada sai do computador por causa do Foka | Um serviço externo recebe as consultas |
| Configuração de rede | Não muda | Altera os adaptadores e precisa restaurar depois |
| Se o app falhar | Só os sites da lista seguem bloqueados | Com DNS local, a navegação por nomes pode parar |
| Subdomínios | Um por um | Pode bloquear todos de uma vez |

