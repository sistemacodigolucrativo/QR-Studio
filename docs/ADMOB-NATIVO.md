# AdMob nativo integrado ao Universal Build

**Estado vigente:** seis formatos e correções AUD-001 a AUD-007 incorporados na `main` pela PR #20. CI candidato aprovado; regressão física e conformidade ainda pendentes. [Progresso](PROGRESSO-IMPLEMENTACOES.md). Os registros abaixo são históricos.

**Consolidação controlada (04/12/2026):** branch `integration/admob-final`, AUD-001 a AUD-007 implementados para regressão, ainda não homologados. [Estado, PRs e evidências](PROGRESSO-IMPLEMENTACOES.md). Os snapshots abaixo descrevem a versão homologada anterior; carteira, IDs e recompensas preservados. SDK/UMP e os seis formatos passam a respeitar o gate central e invalidação por geração; cooldown persistido separado da carteira, Native renova em primeiro plano, debug sempre off/test.

**Homologação funcional de 6/6 formatos:** último APK PROD [47320241445](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47320241445) concluído; tela introdutória de 5 Coins registrada em captura e aumento exato de +5/persistência confirmado pelo responsável. Rewarded comum +1. CI 8/8 nos HEADs auditados. Recusa, fechamento antecipado, frequência e conformidade seguem pendentes. Consulte [progresso vigente](PROGRESSO-IMPLEMENTACOES.md).

## Ajuste de recompensa — 04/12/2026

Decisão do responsável: Rewarded comum concede 1 Coin; Intersticial Premiado concede 5 Coins após evento de recompensa. Os demais quatro formatos não creditam saldo. A introdução e a confirmação do Intersticial Premiado informam 5 Coins. O ledger aceita um crédito positivo em transação única, verifica overflow e publica somente após persistência; as duas recompensas usam a mesma carteira e a mesma chave local. RewardOnce continua impedindo duplicidade por exibição. O valor prometido pelo app é fixo por formato; a quantidade/tipo enviados pelo SDK não alteram automaticamente a economia. No Intersticial Premiado, divergência do callback em relação a 5 / Coin gera diagnóstico e preserva os 5 Coins prometidos após evento válido. Configurar no painel AdMob a quantidade numérica 5 e o item Coin (não quantidade 1 e item 5Coin); o painel Universal Build não edita a configuração remota do AdMob. Esta configuração externa não foi verificada após a captura. Sem alteração de IDs, frequência, armazenamento, resgates ou gatilhos. CI aprovado; o responsável confirmou +5 Coins e persistência em 04/12/2026. Testes complementares pendentes. Os registros anteriores de 1 Coin para o Intersticial Premiado são históricos.


> **Estado vigente:** QR Studio live com seis formatos demonstrados na branch `implementation/admob-rewarded-interstitial`; somente banner ativo na main. [Progresso e rastreabilidade](PROGRESSO-IMPLEMENTACOES.md).

O painel salva config/universal-build-admob.json em cada projeto Android. O Gradle valida e converte as opções em BuildConfig e recursos Android.

## Modos
- off ou ausência de arquivo: nenhum anúncio é requisitado.
- dev e staging: quando habilitado, sempre IDs oficiais de teste do Google (inclusive quando a configuração do console está em live).
- prod: ativa IDs reais somente quando o arquivo está em live, com App ID e unidades válidos; mode=test é convertido para off em produção.
- Google UMP atualiza o consentimento na inicialização do runtime antes de inicializar o SDK. SDK Next-Gen só inicializa com permissão de solicitar anúncios.

## Formatos
- Banner: AdMobFooter() aparece no rodapé quando banner estiver ativo e houver consentimento.
- Intersticial: AdMobRuntime.showInterstitialAtNaturalBreak(activity) deve ser chamado apenas em pausa/transição natural; obedece ao cooldown.
- Rewarded: AdMobRuntime.showRewardedAfterOptIn(activity, onEarned) requer opt-in; RewardedWalletPanel credita +1 após callback válido. Para benefícios sensíveis, avaliar SSV e idempotência no servidor.
- App Open: retorno quente, 60s/300s, sem abertura a frio.
- Native: NativeAdPanel após histórico, NativeAdView/MediaView, Publicidade, AdChoices; sem Coins.
- Intersticial Premiado: introdução Pular/Assistir, +5 após evento válido; alternância e frequência compartilhadas com intersticial comum.
- Acesso às opções de privacidade é exibido quando UMP exigir.

A Base Kotlin oferece o método de intersticial para transições naturais explicitamente sinalizadas pelo aplicativo derivado. O QR Studio usa a ação de iniciar um novo QR Code após o resultado anterior. Rewarded utiliza o botão voluntário +1 e Intersticial Premiado a transição natural +5, ambos na mesma carteira.

## Operação
Selecione o projeto Android no Universal Build, salve IDs e formatos e faça nova compilação. A alteração no GitHub não atualiza APK já instalado. App ID permanece no AndroidManifest para UMP e é também passado programaticamente ao Next-Gen SDK.

Fontes:
https://developers.google.com/admob/android/next-gen/quick-start
https://developers.google.com/admob/android/next-gen/privacy
https://developers.google.com/admob/android/next-gen/banner
https://developers.google.com/admob/android/next-gen/interstitial/single-load
https://developers.google.com/admob/android/next-gen/rewarded/single-load

## Diagnóstico de release

O runtime verifica `canRequestAds()` após iniciar a atualização UMP, após o formulário e também em caso de falha da atualização. O SDK somente inicializa com autorização UMP e a inicialização permanece protegida contra duplicidade.

Em dispositivo registrado como teste, execute `adb logcat -v time -s UniversalAds Ads AndroidRuntime` e abra o aplicativo. A tag `UniversalAds` registra atualização UMP, autorização após o formulário ou erro, início e conclusão da inicialização, pedido de banner e sucesso ou código/mensagem de falha. Não publique logs de diagnóstico sem revisar seu conteúdo. `Banner loaded` comprova carregamento, não disponibilidade contínua de anúncios comerciais. Não clique em anúncios próprios.

## Histórico de homologações anteriores — 04/12/2026

Os registros desta seção e seguintes mantêm a cronologia; estados pendentes antigos foram superados pelo quadro vigente. A recompensa inicial de 1 Coin do Intersticial Premiado foi substituída por 5 Coins. O backlog Revisar depois continua ativo.

## Homologação funcional — 04/12/2026

O QR Studio validou visualmente o banner com conteúdo comercial em `prodRelease`, nos temas claro e escuro, bem como a geração de QR Code e o registro no histórico no tema claro. Referência: [build de diagnóstico 47281005787](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47281005787), revisão QR Studio `7348ec9c3ccf36c92b4ddcd18397773161281a4a`. O resultado demonstra o funcionamento observado, mas não identifica isoladamente a causa original da falha nem garante inventário, receitas ou aprovação permanente do AdMob.

A correção compartilhada usa `navigationBarsPadding()` no contêiner principal, com fundo do tema sob a barra de navegação e contraste do texto primário escolhido pela luminância da cor de marca. As capturas confirmam navegação de três botões; teste com gestos, outros dispositivos e demais formatos de anúncio permanece pendente. Não desative o consentimento, a otimização ou os controles de segurança para forçar a exibição.

### Build definitivo

Após integração à branch principal, utilize o workflow existente `universal-build.yml`, quando disponível no projeto, com `build_target=release-apk`, `android_flavor=prod`, módulo `app` e Java 17. Preserve a configuração de assinatura. O gate de CI produz APK devDebug e AAB prodRelease sem assinatura: não confundir com o APK release assinado. Para testes publicitários, registre o dispositivo de teste e não clique em anúncios próprios. O workflow temporário de diagnóstico do QR Studio não faz parte da versão definitiva.

## Intersticial — integração e testes

O motor exige três transições naturais elegíveis por tentativa de exibição e respeita o intervalo configurado no Universal Build (120 segundos por padrão). O contador é local ao processo e não dispara anúncios por temporizador. O anúncio só pode aparecer quando pré-carregado, com consentimento UMP e Activity em foco; se não houver inventário, a transição continua normalmente. O cache é renovado quando necessário, e uma nova carga é solicitada ao fechar o anúncio. Use `showInterstitialAtNaturalBreak(activity)` exclusivamente em pontos de transição explícitos. A Base Kotlin não contém IDs comerciais de aplicativos derivados. No QR Studio, o gatilho é o botão Novo QR Code após um resultado, não a geração, abertura ou saída do aplicativo. Valide com anúncios de teste primeiro. A frequência de três transições é uma regra conservadora do motor; o intervalo continua configurável no painel existente.


## Homologação do Interstitial — 04/12/2026

- Banner: funcional, homologado visualmente e consolidado nas branches principais.
- Interstitial: implementação e CI aprovados; APK prodRelease assinado gerado no [workflow 47288814140](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47288814140). Exibição comercial em tela cheia comprovada por captura e retorno normal ao aplicativo confirmado pelo responsável. Teste físico do intervalo e nova exibição permanece pendente. Merge do Interstitial ainda pendente na data deste registro.
- Rewarded: suporte nativo inicial existente, sem homologação funcional. Próximo formato previsto. App Open, Native e Rewarded Interstitial permanecem no roadmap.

## Revisar depois — conformidade AdMob / Google Play

Backlog da auditoria de 04/12/2026. As tarefas abaixo não foram implementadas nesta revisão documental. O funcionamento observado não constitui certificação de conformidade nem aprovação do Google. As prioridades indicam risco técnico; itens obrigatórios devem ser resolvidos antes de distribuição pública, independentemente da ordem de desenvolvimento dos formatos.

### P0 — consentimento e tráfego inválido
- [ ] Revisar o ciclo UMP: solicitar atualização a cada inicialização pertinente, inclusive quando o SDK já estiver inicializado; manter inicialização única; verificar canRequestAds() antes de novas solicitações e exibições; reavaliar o estado e a necessidade de acesso às opções de privacidade após callbacks de formulário e erros. Invalidar anúncios pré-carregados quando necessário para respeitar escolhas atualizadas. Não interpretar canRequestAds() como autorização universal de personalização.
- [ ] Verificar mensagens de privacidade, regiões aplicáveis e configurações efetivas na conta AdMob; acesso ao painel não foi comprovado na auditoria.
- [ ] Homologar com IDs de teste ou aparelho registrado como dispositivo de teste, inclusive em release. Não clicar em anúncios próprios, incentivar cliques ou produzir impressões artificiais/repetitivas com anúncios reais. Preservar dev/staging com IDs de teste e impedir publicação acidental de configurações de teste.

### P1 — frequência, posicionamento e transparência
- [ ] Persistir o intervalo de intersticiais além do ciclo do processo, com tratamento de reinício e mudanças de relógio. Hoje o contador e o timestamp são locais ao processo. Considerar limite complementar por aplicativo/bloco no painel AdMob; validar intervalo de 120 s e três transições após a tentativa. Esses valores são parâmetros internos, não exigências universais do Google; respeitar a política contra anúncios recorrentes (não mais de um intersticial por duas ações do usuário).
- [ ] Revisar o gatilho Novo QR Code para garantir uma transição natural antes de iniciar a próxima tarefa, sem surpresa ou cliques acidentais. Não exibir na abertura/saída, durante geração, leitura, compartilhamento ou outra atividade em curso. Manter pré-carregamento e continuidade sem inventário. Verificar comportamento de fechamento conforme a política Google Play de anúncios invasivos (regra de 15 s e exceções aplicáveis); não interferir no controle nativo de fechamento.
- [ ] Reforçar a separação entre banner e controles clicáveis, inclusive opções de privacidade e navegação do sistema; testar tema claro/escuro, teclado, rolagem, orientação, telas pequenas e navegação por gestos. Não sobrepor conteúdo nem simular controles funcionais.
- [ ] Atualizar PRIVACY_POLICY.md do QR Studio para incluir intersticiais e futuros formatos realmente utilizados; disponibilizar link permanente dentro do aplicativo e URL pública adequada na Play Console. Revisar contato, coleta, compartilhamento, retenção, exclusão e direitos. Revisar a declaração Data safety conforme SDK, versão e tratamento efetivo. Avaliar LGPD e demais leis aplicáveis, sem presumir conformidade jurídica.
- [ ] Criar checklist central de conformidade reutilizável na Base Kotlin e por aplicativo: declaração de anúncios, classificação de conteúdo, público-alvo, política de privacidade, Data safety, app-ads.txt, propriedade e prontidão AdMob, requisitos da loja, dispositivos de teste e evidências de homologação APK/AAB. Verificar requisitos aplicáveis no momento da publicação.

### P2 — expansão segura da Base Mestre
- [ ] Unificar exclusão mútua e coordenação de formatos em tela cheia, incluindo Interstitial, Rewarded, App Open e Rewarded Interstitial; impedir sobreposição, respeitar consentimento, estado da Activity, frequência, cache e falhas de carregamento.
- [ ] Preparar configuração específica de público infantil/misto, tratamento de idade e consentimento quando aplicáveis, políticas Families, SDKs de anúncios permitidos, conteúdo e personalização apropriados; não ativar publicidade infantil sem revisão específica.
- [ ] Aplicar regras específicas de Rewarded: escolha voluntária, benefício interno claramente divulgado, entrega somente após evento de recompensa, recusa sem prejuízo ao uso normal e sem incentivo a cliques. Para benefícios com saldo real dentro do aplicativo, avaliar validação servidor/idempotência; não oferecer recompensas monetárias proibidas. Para os demais formatos, auditar as regras específicas antes da homologação.

### Referências oficiais para revalidar antes da distribuição
- [Google Publisher Policies](https://support.google.com/admob/answer/10502938)
- [Interstitial: implementações não permitidas](https://support.google.com/admob/answer/6201362)
- [Interstitial: práticas recomendadas](https://support.google.com/admob/answer/6201350)
- [Banner: posicionamento](https://support.google.com/admob/answer/6275335)
- [Políticas Google Play](https://support.google.com/googleplay/android-developer/answer/18265346)
- [UMP / privacidade Next-Gen](https://developers.google.com/admob/android/next-gen/privacy)
- [Anúncios de teste Next-Gen](https://developers.google.com/admob/android/next-gen/test-ads)
- [Declaração Data safety](https://developers.google.com/admob/android/next-gen/privacy/play-data-disclosure)
- [LGPD / AdMob](https://support.google.com/admob/answer/9930897)
- [Central de ajuda AdMob](https://support.google.com/admob/)
- [Rewarded Next-Gen](https://developers.google.com/admob/android/next-gen/rewarded/single-load)

Não considerar itens pendentes como aprovados. Revalidar as políticas oficiais vigentes na retomada do backlog e registrar evidências de cada correção.

## Rewarded e Coins — implementação inicial (04/12/2026)

- Cada callback de recompensa de anúncio Rewarded voluntariamente aceito credita exatamente 1 Coin interno. Banner, Interstitial comum, cliques, falhas e simples fechamento não geram saldo. O SDK é a fonte do evento e um guard de sessão evita callbacks duplicados.
- Carteira local por instalação, persistida em SharedPreferences privadas, sem dinheiro, transferência, saque, sincronização entre aplicativos ou conta remota. O saldo não é seguro contra aparelho adulterado; exclusão dos dados/desinstalação pode apagar o saldo. Validação SSV e backend idempotente ficam obrigatórios antes de usar saldo para benefícios sensíveis ou sincronizados.
- API de débito `trySpend(cost)` preparada: saldo insuficiente ou falha de persistência não altera o saldo; não há cobrança ou limite de geração de QR Codes nesta etapa. Exemplo futuro: 10 Coins por 10 gerações adicionais; política de franquia e resgate a definir.
- O painel anuncia explicitamente +1 Coin, não abre publicidade automaticamente e não bloqueia as funções atuais. Nenhum ID de produção foi inventado: QR Studio recebeu a unidade Rewarded comercial `ca-app-pub-6870241712967285/5053156639`, configurada pelo responsável com quantidade 1 e item Coin. O App ID e as unidades Banner e Interstitial foram preservados. A branch de homologação separada mantém modo test para devDebug; não usar anúncios comerciais em testes repetitivos. Ativação comercial ainda depende de CI, homologação e consolidação.
- A proteção de tela cheia impede intersticial e rewarded simultâneos; o restante do backlog Revisar depois permanece pendente. O novo formato exige CI, validação física, teste de recusa/fechamento prematuro, persistência, ausência de anúncio, duplicidade e regressão dos formatos existentes antes de merge.
- Referências: https://support.google.com/admob/answer/7313578 e https://developers.google.com/admob/android/next-gen/rewarded/single-load .

## Ajuste visual da carteira — 04/12/2026

A captura de homologação em tema escuro mostrou o saldo acumulado (2 Coins), mas com contraste insuficiente; o usuário confirmou a persistência após reabrir o aplicativo. A carteira passa a usar a cor semântica onBackground explicitamente no saldo, no texto do botão premiado e nas mensagens, com saldo em titleLarge. O rodapé de publicidade recebe 16 dp de espaçamento superior adicional para separar o banner dos controles. A lógica de recompensa, armazenamento, frequência, IDs e consentimento não foi alterada. Validar visualmente em tema claro e escuro e instalar o novo prodRelease sobre a versão anterior sem limpar dados. A homologação de fechamento antecipado sem recompensa e do intervalo do Interstitial continua pendente. Este ajuste não encerra os demais itens de conformidade do backlog.

## App Open — integração inicial (04/12/2026)

O novo formato opcional `appOpen` estende o contrato JSON v1; ausência da chave mantém o formato desligado. Dev/staging usam a unidade de teste oficial; prod live exige ID comercial válido. QR Studio usa o bloco informado pelo responsável, final 8241767614. Não concede Coins.

O motor tenta exibir somente em retorno quente à Activity principal, após pelo menos 60 s em segundo plano, com cache previamente disponível, consentimento válido, sem outro anúncio de tela cheia nem formulário de privacidade. O primeiro lançamento a frio não exibe nem espera anúncio. Intervalo entre tentativas App Open: 300 s; separação de outros anúncios de tela cheia e banner: 30 s após encerramento; parâmetros internos, não limites oficiais do Google. Retorno após clique no banner é excluído, assim como mudanças de configuração e saída do app. O banner é ocultado (sem destruí-lo) enquanto em segundo plano elegível e durante App Open, sendo restaurado após o intervalo. Cache limitado a 55 min, inferior ao máximo documentado de 4 h. Sem anúncio pronto, liberar a Activity e apenas pré-carregar para próxima oportunidade; nenhuma exibição tardia. Limites locais ao processo, sem persistência ainda. Revisar retorno de compartilhamentos, outras Activities, bloqueio de tela, consentimento alterado e apps Families (formato não permitido) antes de distribuição. Homologar com dispositivo de teste. Fontes: https://developers.google.com/admob/android/next-gen/app-open/single-load e https://support.google.com/admob/answer/9341964 .

Evidência anterior: saldo de 3 Coins e banner visível no tema escuro em captura do QR Studio após ajuste visual. Permanecem pendentes fechamento antecipado de Rewarded, frequência física do Interstitial, backlog de conformidade e merge das implementações.

## Estado após homologação App Open — 04/12/2026

CI funcional aprovado nos três repos (8/8). APK prodRelease [47304499101](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47304499101), artifact 15826355794, concluído; responsável confirmou funcionamento após procedimento de retorno quente. Saldo 3 Coins observado na captura anterior; persistência relatada. Não assumir que toda exibição ou fechamento concede recompensa. Frequência, fechamento antecipado, casos de ciclo de vida e conformidade continuam em revisão. Política de privacidade revisada nesta branch para descrever os formatos e a carteira local; falta validar URL pública/in-app, Data safety e configurações efetivas de conta. Consultar [matriz atual](PROGRESSO-IMPLEMENTACOES.md) antes de qualquer merge.

## Native avançado — implementação em branch (04/12/2026)

Formato opcional `native` no contrato v1 (ausente = desligado). QR Studio mantém os IDs anteriores e usa o bloco informado final 5928475791, sem Coins. A Base permanece off. Dev/staging usam o ID demonstrativo oficial 2247696110. NativeAdPanel é um slot composable reutilizável, injetado por MasterNavigation no fim do conteúdo rolável da feature, após histórico no QR Studio; não cria dependência do produto com SDK nem altera o rodapé. NativeAdView/MediaView registram assets com SDK, rótulo localizado Publicidade, espaço AdChoices, sem listeners de clique personalizados. Oculta assets ausentes; conteúdo e tema usam cores semânticas. Uma solicitação por montagem elegível após SDK/UMP, sem loop de retentativa e sem placeholder em no-fill; lease libera anúncio ao sair/alterar consentimento, descarta callbacks tardias e expira após 55min. Durante supressão do banner pelo App Open, o Native também fica invisível; clique SDK marca retorno a excluir do App Open. Sem recompensa, sem cobrança. Homologar visualmente, com dispositivo de teste, AdChoices e Native Validator, mídia e CTA, scroll, ausência de inventário, retorno e regressão dos quatro formatos. Nenhuma aprovação de CI ou física presumida. Referências: https://developers.google.com/admob/android/next-gen/native e https://developers.google.com/admob/android/next-gen/native/advanced , https://support.google.com/admob/answer/6239795 e https://support.google.com/admob/answer/9923650 .

## Intersticial premiado (Beta) — implementação em branch (04/12/2026)

Novo formato opcional `rewardedInterstitial` no schema v1; QR Studio live com unidade final 1533723188, Base off sem IDs comerciais. Teste oficial 5354046379. Compartilha o gatilho Novo QR Code e o limite de três transições e cooldown configurável de 120s com Interstitial comum. Quando ambos têm inventário, alterna, começando pelo premiado; quando só um tem inventário, usa somente o disponível. A introdução descreve 1 Coin e oferece Pular/Assistir, sem temporizador; recusa, voltar ou saída não geram crédito nem outro anúncio na mesma transição. A oferta consome a oportunidade de frequência. Cache 55min, UMP antes de carregar/exibir, exclusão de anúncios de tela cheia, separação adicional de 30s após outros formatos de tela cheia para transição natural, cancelamento da introdução no onStop. O evento de recompensa usa RewardOnce e a mesma CoinWallet/CoinLedger, sem mudar a chave, armazenamento ou débito. O exemplo da Base não cria gatilho artificial; derivados devem chamar a API em transições próprias. CI e teste físico pendentes. Referências: https://developers.google.com/admob/android/next-gen/rewarded-interstitial/single-load e https://support.google.com/admob/answer/7313578 .

Nativo: captura do responsável em 04/12 mostra Publicidade, AdChoices, vídeo, CTA e banner. Saldo 0 na captura vs 3 anteriormente: causa não estabelecida; verificar instalação compatível, dados e assinatura. Cabeçalho sobre barra de status também observado; não corrigido nesta etapa. Sem prova de regressão no ledger. 
