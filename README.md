# QR Studio — MVP 0.1.0

Aplicativo Android derivado do Kotlin Master Boilerplate. O núcleo compartilhado foi sincronizado nas branches de desenvolvimento (36/36 arquivos idênticos), preservando a identidade e as funções próprias do QR Studio.

**Estado atual (04/12/2026):** [progresso, mapeamento e últimas implementações](docs/PROGRESSO-IMPLEMENTACOES.md). Main com banner consolidado; branch `implementation/admob-app-open` com Banner, Interstitial, Rewarded + Coins e App Open funcionando no aparelho de homologação. Os três últimos formatos ainda não foram mesclados.

## Entrega inicial

- Geração de QR Code para links e textos, offline, com ZXing.
- Interface Kotlin e Jetpack Compose com ViewModel, Koin e arquitetura MVVM.
- Histórico local persistente com Room, com reabertura e exclusão.
- Compartilhamento de texto. A imagem do QR ainda não é exportada.
- Validação da entrada (máximo 1024 bytes UTF-8).
- Testes unitários da geração e teste instrumental inicial da interface.
- Identificador de publicação reservado: br.com.sistemacodigolucrativo.qrstudio.

## Próximos trabalhos

- Leitor de QR Code com CameraX/ML Kit e permissões apropriadas.
- Compartilhar/exportar imagem (FileProvider), favoritos, categorias, formatos Wi-Fi/VCard.
- Identidade visual e ícone próprios, testes reais e acessibilidade.
- Configuração de assinatura release com chave do proprietário, políticas e envio AAB à Play.
- Revisar consentimento AdMob/Google UMP, frequência, fechamento antecipado de Rewarded, ciclo de vida App Open, regressões e políticas Play Store; implementar Native avançado e Rewarded Interstitial separadamente.

Os recursos de câmera e exportação de imagem ainda não estão implementados. O QR Studio não limita a geração de QR Codes nem cobra Coins nesta etapa. A API de débito foi preparada para futuros resgates; 10 Coins por 10 gerações adicionais é exemplo de regra ainda não definida.

## AdMob e Universal Build

O módulo `:core:ads` usa SDK Next-Gen 1.7.0 e UMP 4.0.0. Na branch funcional `implementation/admob-app-open`, o JSON v1 está em modo live com quatro formatos ativos; na main somente banner está ativo. A Base Kotlin permanece off. O console salva a configuração por branch, não atualiza automaticamente um APK instalado. A opção App Open do painel ainda está em PR independente.

- Banner adaptativo no rodapé.
- Interstitial no botão Novo QR Code após resultado: três transições elegíveis e intervalo de 120s entre tentativas.
- Rewarded voluntário: 1 Coin por evento SDK; saldo acumulado local, persistente e visível. Nenhum outro formato concede Coins.
- App Open: retorno quente após 60s em segundo plano, anúncio já carregado, intervalo 300s; 30s de separação dos anúncios em tela cheia e supressão do banner. Sem anúncio na primeira abertura a frio.
- Native e Rewarded Interstitial: planejados, não implementados.

[Contrato e limites](docs/ADMOB-NATIVO.md) · [Rastreabilidade](docs/PROGRESSO-IMPLEMENTACOES.md) · [Universal Build](https://github.com/sistemacodigolucrativo/Universal-Build/blob/implementation/admob-app-open/docs/CONSOLE-UX-ADMOB-PROGRESSO.md).

## Como testar

A pipeline executa validações de configuração, ktlint/detekt, testes unitários, lint, compilação de APK devDebug, APK prodRelease e AAB prodRelease sem assinatura; o gate disponibiliza debug e AAB unsigned. **Homologação física: sempre APK prodRelease assinado**, usando `release-apk` / `prod` na branch funcional, com aparelho registrado como teste no AdMob. Debug apenas CI/diagnóstico; AAB assinado apenas para futura distribuição. [Último APK App Open aprovado](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47304499101) (artifact 15826355794, expiração prevista 18/12/2026). Instale sobre versão compatível, sem limpar dados. Secrets próprios nunca incluídos no Git. Não há publicação Play comprovada.

O template fonte é: https://github.com/sistemacodigolucrativo/Kotlin-Master-Boilerplate
O painel de build é: https://sistemacodigolucrativo.github.io/Universal-Build/
