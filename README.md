# 🛡 RegisCar Boot

Utilitário independente de resgate e seleção de tema padrão (tela inicial / launcher) para centrais multimídia Android do ecossistema **REGISCAR**.

## Para que serve?
Se algum dia a launcher principal travar ou você quiser alternar rapidamente entre o **RegisCar Launcher** e o **Tema Original de Fábrica** da sua central, basta abrir o **RegisCar Boot**:
- Detecta automaticamente a plataforma da central (**NWD/K4811**, **FYT/SYU UIS7862/UIS8581**, **Topway TS10/TS18**, **XYAuto AC8227L/YT9216**, **MTC/PX5/PX6**, **Allwinner T3/T5/K2501** ou **Android Padrão**).
- Abre com 1 toque o **Seletor do Android (App de Início Padrão)** ou as **Configurações da Central (Tema Padrão OEM)**.
- Lista todas as launchers instaladas e permite **abrir imediatamente** o tema original de fábrica com 1 toque.

## Compilação
```powershell
powershell -ExecutionPolicy Bypass -File .\build_apk.ps1
```
