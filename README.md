# CLOCK

Despertador para Android, escrito em **Kotlin + Jetpack Compose**, que **só desliga depois que você conclui as missões configuradas**. A ideia é simples: para silenciar o alarme, você precisa estar acordado de verdade.

## Missões

Cada alarme pode combinar várias missões; todas precisam ser concluídas em sequência para silenciar o alarme.

1. **Matemática**: contas nos níveis Fácil, Médio e Difícil, com teclado numérico próprio.
2. **Sacudir o celular**: usa o acelerômetro, com meta de sacudidas e sensibilidade por dificuldade.
3. **Código de barras / QR code**: usa CameraX + ML Kit. Permite cadastrar um código específico (por exemplo, um no banheiro ou na cozinha) ou aceitar qualquer código.
4. **Digitar texto (captcha)**: gera códigos aleatórios; no modo Difícil, diferencia maiúsculas de minúsculas.
5. **Dar passos**: usa o pedômetro do aparelho (`TYPE_STEP_DETECTOR`), com alternativa automática pelo acelerômetro.
6. **Jogo da memória**: grade em que é preciso memorizar e repetir os blocos iluminados.

## Sons e alertas

- Sons de alarme incluídos no app.
- **Áudio próprio**: escolha qualquer arquivo de áudio do celular. Se o arquivo for removido, o app volta para o toque padrão.
- **Volume crescente** e **flash estroboscópico** opcional, ativado após alguns segundos.

## Mecanismos anti-trapaça

- **Tela cheia sobre a tela de bloqueio** (`FullScreenIntent`, `setShowWhenLocked`, `setTurnScreenOn`, `FLAG_KEEP_SCREEN_ON`).
- **Bloqueio do botão Voltar e reabertura automática** caso você saia da tela antes de concluir as missões.
- **Trava de volume**: bloqueia os botões físicos de volume e monitora o `STREAM_ALARM` continuamente.
- **Serviço em primeiro plano** (`AlarmService`) com `PARTIAL_WAKE_LOCK` e `AlarmManager.setAlarmClock()`.
- **Reagendamento automático** após reinicialização (`BootReceiver`), mudança de horário/fuso ou atualização do app.
- **Verificação de despertar**: alguns minutos depois de desligado, o app pergunta se você continua acordado; sem resposta a tempo, o alarme toca de novo.

## Compilar e executar

Requisitos: JDK 17 e Android SDK 35.

```bash
./gradlew testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Também é possível abrir o projeto no Android Studio e executar direto em um dispositivo. Prefira um aparelho físico para testar câmera, acelerômetro e pedômetro.

Na tela principal, o botão **▶ (Testar)** de cada alarme dispara o toque e as missões na hora, sem esperar o horário.

## Licença

Distribuído sob a licença MIT. Veja [LICENSE](LICENSE).
