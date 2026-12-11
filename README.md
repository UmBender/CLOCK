# CLOCK (Android)

Aplicativo despertador Android em **Kotlin + Jetpack Compose** inspirado no **Alarm Clock Xtreme**, projetado para **não desligar até que todas as tarefas configuradas sejam concluídas**.

## Recursos
- **6 Missões Obrigatórias** (combináveis no mesmo alarme): Matemática, Sacudir o Celular, Código de Barras / QR Code, Digitar Texto (Captcha), Dar Passos (pedômetro + acelerômetro) e Jogo da Memória.
- **MP3 / Áudio Próprio**: escolha qualquer arquivo de áudio do celular com permissão persistente e fallback automático para o toque padrão caso o arquivo seja removido.
- **Anti-Trapaça**: tela cheia sobre a tela de bloqueio, bloqueio do botão Voltar + reabertura automática, volume crescente, trava de volume, reagendamento após reinicialização e verificação pós-despertar (Wake-up Check).

## Compilar e instalar no celular
```bash
gradle testDebugUnitTest assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk
```
