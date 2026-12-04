# AdMob nativo integrado ao Universal Build

O painel salva config/universal-build-admob.json em cada projeto Android. O Gradle valida e converte as opções em BuildConfig e recursos Android.

## Modos
- off ou ausência de arquivo: nenhum anúncio é requisitado.
- dev e staging: quando habilitado, sempre IDs oficiais de teste do Google (inclusive quando a configuração do console está em live).
- prod: ativa IDs reais somente quando o arquivo está em live, com App ID e unidades válidos; mode=test é convertido para off em produção.
- Google UMP atualiza o consentimento na inicialização do runtime antes de inicializar o SDK. SDK Next-Gen só inicializa com permissão de solicitar anúncios.

## Formatos
- Banner: AdMobFooter() aparece no rodapé quando banner estiver ativo e houver consentimento.
- Intersticial: AdMobRuntime.showInterstitialAtNaturalBreak(activity) deve ser chamado apenas em pausa/transição natural; obedece ao cooldown.
- Recompensado: AdMobRuntime.showRewardedAfterOptIn(activity, onEarned) requer opt-in e não credita moedas automaticamente. Para saldo real é necessário backend com SSV e idempotência.
- Acesso às opções de privacidade é exibido quando UMP exigir.

A Base Kotlin oferece o método de intersticial para transições naturais explicitamente sinalizadas pelo aplicativo derivado. O QR Studio usa a ação de iniciar um novo QR Code após o resultado anterior. Rewarded continua sem gatilho de carteira no QR Studio.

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

## Homologação funcional — 04/12/2026

O QR Studio validou visualmente o banner com conteúdo comercial em `prodRelease`, nos temas claro e escuro, bem como a geração de QR Code e o registro no histórico no tema claro. Referência: [build de diagnóstico 47281005787](https://github.com/sistemacodigolucrativo/QR-Studio/actions/runs/47281005787), revisão QR Studio `7348ec9c3ccf36c92b4ddcd18397773161281a4a`. O resultado demonstra o funcionamento observado, mas não identifica isoladamente a causa original da falha nem garante inventário, receitas ou aprovação permanente do AdMob.

A correção compartilhada usa `navigationBarsPadding()` no contêiner principal, com fundo do tema sob a barra de navegação e contraste do texto primário escolhido pela luminância da cor de marca. As capturas confirmam navegação de três botões; teste com gestos, outros dispositivos e demais formatos de anúncio permanece pendente. Não desative o consentimento, a otimização ou os controles de segurança para forçar a exibição.

### Build definitivo

Após integração à branch principal, utilize o workflow existente `universal-build.yml`, quando disponível no projeto, com `build_target=release-apk`, `android_flavor=prod`, módulo `app` e Java 17. Preserve a configuração de assinatura. O gate de CI produz APK devDebug e AAB prodRelease sem assinatura: não confundir com o APK release assinado. Para testes publicitários, registre o dispositivo de teste e não clique em anúncios próprios. O workflow temporário de diagnóstico do QR Studio não faz parte da versão definitiva.

## Intersticial — integração e testes

O motor exige três transições naturais elegíveis por tentativa de exibição e respeita o intervalo configurado no Universal Build (120 segundos por padrão). O contador é local ao processo e não dispara anúncios por temporizador. O anúncio só pode aparecer quando pré-carregado, com consentimento UMP e Activity em foco; se não houver inventário, a transição continua normalmente. O cache é renovado quando necessário, e uma nova carga é solicitada ao fechar o anúncio. Use `showInterstitialAtNaturalBreak(activity)` exclusivamente em pontos de transição explícitos. A Base Kotlin não contém IDs comerciais de aplicativos derivados. No QR Studio, o gatilho é o botão Novo QR Code após um resultado, não a geração, abertura ou saída do aplicativo. Valide com anúncios de teste primeiro. A frequência de três transições é uma regra conservadora do motor; o intervalo continua configurável no painel existente.
