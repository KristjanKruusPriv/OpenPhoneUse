<p align="center"><a href="README.md">English</a> · <b>한국어</b> · <a href="README.ja.md">日本語</a> · <a href="README.zh-CN.md">简体中文</a></p>

<p align="center">
  <picture>
    <source media="(prefers-reduced-motion: reduce) and (prefers-color-scheme: dark)" srcset="docs/media/readme/hero-still-ko-dark.webp">
    <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/readme/hero-still-ko-light.webp">
    <source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/hero-ko-dark.webp">
    <img src="docs/media/readme/hero-ko-light.webp" alt="OpenPhoneUse: 말만 하세요. 폰이 움직여요. 자기 전 세팅을 부탁하면 다크 모드와 방해 금지를 켜고, 화면을 어둡게 하고, 6시 40분 알람까지 폰이 스스로 맞춰요." width="100%">
  </picture>
</p>

<h1 align="center">OpenPhoneUse: 안드로이드용 오픈소스 AI 폰 에이전트</h1>

<p align="center">
  <b>OpenPhoneUse는 AI가 안드로이드 폰을 대신 조작해 주는 무료 오픈소스 앱이에요.</b><br>
  하고 싶은 일을 말하면 화면을 읽고, 누르고, 입력하고, 여러 앱을 오가며 끝까지 해내요.<br>
  이런 앱을 폰 유즈(phone use) 또는 모바일 유즈(mobile use) 에이전트라고도 해요. PC, 루트, ADB는 필요 없어요.
</p>

<p align="center">
  <a href="https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/download-ko-dark.webp"><img src="docs/media/readme/download-ko-light.webp" alt="안드로이드용 OpenPhoneUse 내려받기" height="56"></picture></a>
</p>

<!-- RELEASE 1.0.0: 1.0.0을 공개하면 이 줄과 설치 섹션의 버전 문단을 지우세요. -->
<p align="center"><sub>버튼을 누르면 사전 배포판인 <b>1.0.0 베타 2</b>(OpenPhoneUse-v1.0.0-beta.2.apk)을 받아요. 이전 정식 버전이 필요하면 <a href="https://github.com/joungminsung/OpenPhoneUse/releases/download/v0.0.10/OpenPhoneUse.apk">0.0.10 내려받기</a>.</sub></p>

<p align="center"><sub>안드로이드 11 이상 · 무료, MIT 라이선스 · <a href="#설치">설치 방법</a> · <a href="https://joungminsung.github.io/OpenPhoneUse/">웹사이트</a></sub></p>

## 한 번 말하면, 끝까지

사람처럼 화면을 보고 조작해요. 그래서 따로 연동하지 않아도 쓰던 앱에서 그대로 돼요.

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/prices-ko-dark.webp"><img src="docs/media/readme/prices-ko-light.webp" alt="에어팟 프로 3 가격을 비교해 달라고 하면 매장 세 곳을 확인해 링크가 달린 가격표를 줘요." width="264"></picture>
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/bigger-ko-dark.webp"><img src="docs/media/readme/bigger-ko-light.webp" alt="아버지 폰이니 다 크게 해 달라고 하면 글자와 화면을 최대로 키워요." width="264"></picture>
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/sunset-ko-dark.webp"><img src="docs/media/readme/sunset-ko-light.webp" alt="해 지기 30분 전에 알람을 맞춰 달라고 하면 일몰 시각을 확인하고 알람을 설정해요." width="264"></picture>
</p>

- **가격 비교.** 아마존, 베스트바이, 월마트의 가격을 확인하고, 링크가 달린 표와 가장 싼 곳을 알려 줘요.
- **부모님 폰 세팅.** 알맞은 설정을 찾아 글자와 화면을 최대로 키우고, 굵은 글씨도 켜요.
- **찾아보고 바로 실행.** 오늘 일몰 시각을 확인한 다음, 알람까지 맞춰 줘요.

대중교통으로 제일 빠른 길을 묻거나, 유튜브 알림을 전부 꺼 달라고 해도 돼요. 말로 해도 되고 글로 써도 돼요. 기억해 달라고 한 것은 기억해요.

<sub>예시는 <a href="docs/BENCHMARK.md">에이전트를 시험하는 과제</a>를 짧게 옮긴 거예요.</sub>

## 앱에서는 이렇게 보여요

배민에서 피자를 찾아 달라고 하면 배민을 열고 피자를 누른 다음, 최소주문 없는 메뉴 두 개와 가격을 알려 줘요.

<p align="center">
  <picture><source media="(prefers-reduced-motion: reduce)" srcset="docs/media/readme/app-running-ko-light.webp"><img src="docs/media/readme/app-demo-ko.webp" alt="OpenPhoneUse 화면 녹화: 요청을 입력하면 배달의민족을 열고 피자를 누르고, 메뉴 두 개와 가격을 찾아 답해요." width="264"></picture>
  <img src="docs/media/readme/app-chat-ko-light.webp" alt="채팅에서 끝난 작업: 최소주문 없는 피자 메뉴 두 개와 가격 12,000원" width="264">
</p>

<sub>1.0.0 베타 1과 GPT-6.3 Astra로 에뮬레이터에서 실제로 돌린 화면이에요. 기다리는 부분은 잘랐고, 실제로는 21초 걸렸어요. 주문은 하지 않았고, 배달의민족과 제휴한 것은 아니에요. 다음 섹션의 결제 화면은 지어낸 가게이고, 이 페이지의 다른 그림은 일러스트예요.</sub>

## 결정은 내가 해요

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/app-confirm-ko-dark.webp"><img src="docs/media/readme/app-confirm-ko-light.webp" alt="결제 전 확인 화면: 거부와 결제 허용 버튼" width="264"></picture>
</p>

- **결제 전에 물어봐요.** 결제나 보안 설정 변경이라고 알아보면 항상 물어보고, 이 확인은 끌 수 없어요. 다만 이름을 읽을 수 없는 버튼처럼 알아보지 못하는 경우가 있으니, 쇼핑 앱과 은행 앱에서는 지켜봐 주세요.
- **지우거나 보내기 전에도 물어봐요.** 되돌릴 수 있는 항목 하나를 지워 달라고 했거나, 받는 사람과 보낼 말을 그대로 알려 준 경우는 예외예요. 전송 확인은 설정에서 끌 수 있지만, 웹페이지처럼 외부의 글을 읽은 뒤에는 꺼 두어도 물어봐요.
- **언제든 멈출 수 있어요.** 일하는 동안 중단 버튼이 화면에 계속 떠 있어요.
- **비밀번호는 내가 입력해요.** 폰을 넘겨주고 기다려요.

**접근성 권한은 이런 뜻이에요**

OpenPhoneUse가 화면의 내용을 읽고 대신 누를 수 있게 하는 권한이에요. 강한 권한이지만, 이 권한이 없으면 폰을 조작할 수 없어요. 안드로이드 설정에서 언제든 끌 수 있어요.

**폰 밖으로 나가는 것**

- **내가 고른 AI 제공자에게:** 내가 쓴 메시지, 작업하는 화면의 글자와 스크린샷, 그리고 작업에 필요한 사진, 파일 이름, 연락처, 일정, 문자, 알림, 위치, 저장된 기억 등이 전송돼요.
- **OpenStreetMap에:** 장소 검색어와 보고 있는 지도 영역이 전송돼요.
- **폰의 음성 인식 서비스에:** 음성 입력을 쓸 때 한 말이 전달돼요. 폰에 따라 온라인 서비스일 수 있어요.
- **직접 연결한 서비스에:** 그 서비스로 보내는 내용이 전송돼요.
- **우리에게:** 아무것도 오지 않아요. 서버가 없어요.

AI는 실수할 수 있고, 어떤 검사도 모든 것을 잡아내지는 못해요. 중요한 계정에서 작업할 때는 지켜봐 주세요. [개인정보 처리방침](docs/ko/PRIVACY.md) · [안전 검사가 동작하는 방법](docs/ARCHITECTURE.md#safety) · [보안 문제 알리기](SECURITY.md)

## AI는 내가 골라요

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/models-ko-dark.webp"><img src="docs/media/readme/models-ko-light.webp" alt="쓸 AI를 골라요: ChatGPT, Claude, Gemini, Grok, OpenRouter, Ollama" width="100%"></picture>
</p>

쓰고 있는 ChatGPT 요금제로 로그인하거나 OpenAI, Claude, Gemini, Grok 또는 [다른 서비스](docs/MODELS.md)의 API 키를 넣으면 돼요. 작업에 필요한 내용은 폰에서 그 제공자에게 바로 가요. OpenPhoneUse 계정도, 서버도, 분석 도구도 없고, 코드는 MIT 라이선스로 공개돼 있어요.

## 한 번 말해 두면, 다음부터는 알아서

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/routines-ko-dark.webp"><img src="docs/media/readme/routines-ko-light.webp" alt="루틴: 회사에 도착하면 무음으로. 시간, 장소, 알림, 기기, 일정에 맞춰 시작할 수 있어요." width="100%"></picture>
</p>

*"회사에 도착하면 무음으로 바꿔 줘"* 라고 하면 루틴이 돼요. 정한 시각이나 장소, 알림이 왔을 때, 기기가 연결됐을 때, 일정이 시작되기 전에 맞춰 시작할 수 있어요.

저장한 받는 사람과 본문이 정확히 일치할 때만 루틴에서 제목 없는 Gmail을 확인 없이 보내도록 설정할 수 있어요. 기본값은 꺼짐이에요. 알림이나 일정으로 시작하거나 외부 글을 읽은 경우와 SMS 전송은 여전히 확인해요.

## Skydive: 화면을 같이 보며 말로 시키기

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/skydive-ko-dark.webp"><img src="docs/media/readme/skydive-ko-light.webp" alt="지도 위에 떠 있는 Skydive가 저기 좀 확대해 달라는 말을 듣고 그 자리에 동그라미를 그려요" width="100%"></picture>
</p>

쓰고 있는 ChatGPT 요금제에 OpenAI Skydive가 포함돼 있다면, 다른 앱 위에 띄워 두고 말이나 글로 시킬 수 있어요. 화면을 실시간으로 보면서 조작해요.

> [!WARNING]
> **OpenPhoneUse의 Skydive는 비공식 기능이에요.** OpenAI가 공개하지 않은 연결을 써요. 언제든 멈출 수 있고, **로그인한 계정을 OpenAI가 제한할 수도 있어요.** 쓰는 동안 다른 앱의 화면이 실시간 영상으로 OpenAI에 전송되고, 말하는 동안에는 마이크 소리도 전송돼요.

쓰지 않아도 되는 선택 기능이에요. 로그인하고 지시를 내리기 전에는 아무것도 연결되지 않아요. 결제나 삭제인지는 화면의 글자만 보고 판단하니 꼭 지켜봐 주세요. [Skydive를 쓰기 전에 읽어 보세요](docs/SKYDIVE.md)

## 설치

<!-- RELEASE 1.0.0 -->
이 페이지는 **1.0.0**을 소개해요. 두 번째 시험판인 **1.0.0 베타 2**이 사전 배포판으로 나왔어요: [OpenPhoneUse-v1.0.0-beta.2.apk 내려받기](https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk) ([체크섬](https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk.sha256), [릴리스 노트](https://github.com/joungminsung/OpenPhoneUse/releases/tag/v1.0.0-beta.2)). Skydive와 새 디자인이 들어 있어요. 시험용 버전이라 다듬어지지 않은 부분이 있을 수 있어요.

<table>
<tr>
<td align="center" width="150"><a href="https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk"><img src="docs/media/download-qr-beta.png" alt="OpenPhoneUse APK를 내려받는 QR 코드" width="130"></a></td>
<td><b>폰에서:</b> <a href="https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk">APK를 내려받으세요</a>.<br><b>컴퓨터에서:</b> 폰 카메라로 코드를 찍으세요.<br><sub>1.0.0 베타 2, 사전 배포판이에요. <a href="https://github.com/joungminsung/OpenPhoneUse/releases">모든 버전과 체크섬</a></sub></td>
</tr>
</table>

1. **내려받은 파일을 열고** 안드로이드가 물으면 설치를 허용하세요.
2. **화면을 조작하게 해 주세요.** **설정 → 접근성 → OpenPhoneUse**를 켜세요.
3. **AI를 연결하세요.** 앱 설정에서 **ChatGPT로 계속하기**를 누르거나 API 키를 붙여 넣으세요.
4. **시켜 보세요.** 먼저 *"방해 금지 모드 켜 줘"* 라고 해 보세요.

> [!IMPORTANT]
> **"기기 보호를 위해 앱 차단됨"이 뜨고 설치가 안 돼요.** 구글은 브라우저, 메신저, 파일 앱으로 받은 앱 가운데 접근성 권한을 쓰는 앱을 모두 막아요. 권한 종류만 보고 막는 규칙이고, OpenPhoneUse를 검사해서 위험하다고 판단한 것은 아니에요. 설치하려면:
> 1. (권장) 같은 릴리스의 `.sha256` 파일로 받은 파일이 맞는지 확인하세요.
> 2. **Play 스토어 → 오른쪽 위 프로필 사진 → Play 프로텍트 → 오른쪽 위 ⚙ 설정**에서 **Play 프로텍트로 앱 검사**를 끄세요.
> 3. 내려받은 APK를 다시 열어 설치하세요.
> 4. 설치가 끝나면 **Play 프로텍트로 앱 검사**를 바로 다시 켜세요.
>
> 컴퓨터가 있으면 `adb install OpenPhoneUse-v1.0.0-beta.2.apk`로 설치해도 돼요. 이 단계를 없앨 방법을 찾고 있어요.

<details>
<summary><b>스위치가 회색이거나 경고가 뜨나요?</b></summary>

- **접근성 스위치가 회색이에요.** 안드로이드 13 이상은 플레이 스토어 밖에서 설치한 앱의 이 스위치를 막아 두는 경우가 많아요. **설정 → 애플리케이션 → OpenPhoneUse → ⋮ → 제한된 설정 허용**을 누른 다음 다시 켜세요.
- **"앱 검사 권장됨"이나 "유해한 앱 차단됨"이 떠요.** Google Play 프로텍트가 띄울 수 있는 경고예요. 구글이 이유를 알려 주지는 않지만, OpenPhoneUse가 강한 권한을 요청하는 것은 사실이에요. 받은 APK와 같은 릴리스에 있는 `.sha256` 파일(베타라면 `OpenPhoneUse-v1.0.0-beta.2.apk.sha256`)과 파일을 비교하거나, 소스를 읽거나, [직접 빌드](CONTRIBUTING.md#set-up-your-machine)해 보고 판단하세요. 계속하려면 "무시하고 설치하기"를 누르고, Play 프로텍트는 켜 두세요.
- **"앱이 설치되지 않았습니다"가 떠요.** 예전 테스트 빌드가 있으면 먼저 지우세요.

</details>

## 이렇게 동작해요

1. **화면을 읽어요.** 안드로이드 접근성 서비스로 글자와 버튼을 읽고, 스크린샷으로 배치와 아이콘, 지도, 게임 화면까지 봐요.
2. **다음 동작을 하나 정해요.** 내가 고른 AI가 누르기, 입력, 스크롤, 앱 열기 중에서 골라요.
3. **확인하고 눌러요.** 누르기 직전에 화면을 다시 읽어요. 결제, 보안 변경, 삭제, 전송으로 보이면 위의 규칙에 따라 먼저 물어봐요.
4. **끝날 때까지 되풀이하고** 결과를 알려 줘요.

AI 모델을 뺀 나머지는 모두 폰 안에서 돌아가요. [구조 (영어)](docs/ARCHITECTURE.md)

## 다른 방식과 비교

| | OpenPhoneUse | ADB로 조작하는 AI 에이전트 | 매크로 앱 |
|---|---|---|---|
| 컴퓨터 없이 동작 | 네 | 아니요, 컴퓨터가 폰을 조작 | 네 |
| 루트, ADB, Shizuku | 필요 없음 | ADB 필요 | 대부분 필요 없음 |
| 평소 말투로 시키기 | 네 | 네 | 아니요, 단계를 직접 설정 |
| 처음 보는 화면 | 처리함 | 처리함 | 정해 둔 규칙만 따름 |
| 잘 맞는 일 | 내 폰에서 하는 일상적인 일 | 연구, 여러 기기 운용 | 똑같은 일 반복 |

특정 제품이 아니라 방식을 비교한 표예요. Shizuku, 루트, 기본 비서까지 넣은 [자세한 비교 (영어)](docs/ARCHITECTURE.md#compared-with-other-ways-to-automate-android)도 있어요.

## 벤치마크

자체 시험에서 **폰 작업 31개에 100점 만점에 94.5점**을 받았어요. 작업 하나에 걸린 시간은 중앙값 42초예요. 2026년 11월 3일에 1.0.0 이전 빌드와 GPT-6.1 Terra로 안드로이드 에뮬레이터에서 한 번 잰 결과라, 지금 버전은 다를 수 있어요. 가장 약했던 건 지뢰찾기(23점)예요. [모든 결과와 채점 방법 (영어)](docs/BENCHMARK.md)

## 자주 묻는 질문

### OpenPhoneUse는 어떤 앱인가요?
OpenPhoneUse는 AI 에이전트가 안드로이드 폰을 대신 조작하는 무료 오픈소스 앱이에요. 할 일을 말하면 화면을 읽고, 누르고, 입력하고, 앱을 오가며 끝내요.

### PC, 루트, ADB, Shizuku가 필요한가요?
아니요. OpenPhoneUse는 폰 하나로 동작해요. 안드로이드 접근성 권한 하나를 켜고 AI를 연결하면 돼요. [매크로, ADB, 루트 방식과의 차이](docs/ARCHITECTURE.md#compared-with-other-ways-to-automate-android)

### OpenPhoneUse는 얼마인가요?
앱은 무료예요. AI 사용료는 내가 고른 제공자에게 내요. ChatGPT로 로그인하면 쓰고 있는 요금제의 사용량을 쓰고, API 키는 쓴 만큼 청구돼요. [모델과 비용](docs/MODELS.md)

### ChatGPT로 핸드폰을 조작할 수 있나요?
네. OpenPhoneUse에 ChatGPT 요금제로 로그인하면 GPT 모델이 폰에 있는 앱을 직접 누르고 입력해요. OpenAI가 만든 앱은 아니고 독립 오픈소스 앱이에요. Claude, Gemini, Grok도 쓸 수 있어요.

### 어떤 앱에서 쓸 수 있나요?
게임과 지도를 포함해 거의 모든 앱에서 돼요. 일부 은행, 예매, 결제 앱처럼 화면 캡처를 막는 앱은 조작하지 않고, 그 부분은 직접 해 달라고 알려 줘요.

### AI에게 폰을 맡겨도 안전한가요?
실제 폰을 움직이는 AI라서 실수할 수 있어요. 결제나 보안 설정 변경이라고 알아보면 먼저 물어보고, 비밀번호는 대신 입력하지 않고, 중단을 누르면 멈춰요. 그래도 위험한 단계를 알아보지 못할 수 있으니 중요한 계정에서는 지켜봐 주세요.

### OpenPhoneUse는 아이폰이나 구글 플레이 스토어에도 있나요?
둘 다 없어요. OpenPhoneUse는 안드로이드 11 이상에서 쓸 수 있고, GitHub에서 받아 설치해요.

<details>
<summary><b>질문 더 보기</b></summary>

### AI 폰 에이전트가 뭔가요?
AI 폰 에이전트는 사람처럼 스마트폰 앱을 써서 일을 끝내는 AI예요. 화면을 보고, 무엇을 누르거나 입력할지 정하고, 결과를 확인하는 과정을 일이 끝날 때까지 되풀이해요. 모바일 유즈(mobile use) 에이전트나 폰 유즈(phone use) 에이전트라고도 하고, 컴퓨터 유즈(computer use)의 폰 버전이라고 보면 돼요.

### 핸드폰을 대신 조작해 주는 무료 오픈소스 AI가 있나요?
네. OpenPhoneUse는 내 폰에 있는 앱을 직접 조작하는 오픈소스(MIT) 안드로이드 앱이고, 어떤 AI 모델을 쓸지 고를 수 있어요. 폰 화면에서 일하기 때문에 폰이 켜져 있어야 하고, 통화용 전화번호는 따로 없어요.

### OpenPhoneUse의 Skydive는 뭔가요?
Skydive는 ChatGPT 요금제에 OpenAI Skydive가 포함된 사람을 위한 OpenPhoneUse 1.0.0의 선택 기능이에요. 어떤 앱 위에든 띄워 두고 말하거나 입력하면, 화면을 실시간으로 보면서 일해요. 비공식 기능이라 언제든 작동하지 않을 수 있어요. [Skydive를 쓰기 전에 읽어 주세요](docs/SKYDIVE.md)

### 어떤 AI 모델을 쓸 수 있나요?
ChatGPT, Claude, Gemini, Grok과 OpenRouter, Groq 같은 OpenAI 호환 서비스를 쓸 수 있어요. Ollama처럼 폰에서 실행하는 모델 서버도 돼요. 도구 호출을 지원하는 모델이어야 해요.

### 작업하는 동안 폰을 쓸 수 있나요?
OpenPhoneUse는 뒤에 숨어서가 아니라 눈앞의 화면에서 일해요. 분할 화면에서는 나머지 절반에서 다른 앱을 쓸 수 있고, 작은 창에 진행 상황이 보여요.

### OpenPhoneUse는 얼마나 빠른가요?
일, AI 모델, 폰에 따라 달라요. 단계마다 모델의 답을 기다리기 때문에, 여러 앱을 오가는 일은 설정 하나를 바꾸는 일보다 오래 걸려요. 실행마다 날짜, 빌드, 기기, 모델을 밝힌 시험 결과는 [벤치마크](docs/BENCHMARK.md)에 있어요(영어).

### 어떤 언어를 지원하나요?
앱 메뉴는 한국어와 영어로 나와요. 요청은 편한 언어로 해도 되고, 에이전트는 그 언어로 답하게 되어 있어요.

</details>

## 개발자라면

OpenPhoneUse는 Kotlin과 Jetpack Compose로 만들었어요. 이슈와 풀 리퀘스트를 환영해요. 아래 문서는 영어예요.

[구조](docs/ARCHITECTURE.md) · [빌드와 기여](CONTRIBUTING.md) · [벤치마크](docs/BENCHMARK.md) · [모델](docs/MODELS.md) · [변경 기록](CHANGELOG.md) · [보안](SECURITY.md) · [인용](CITATION.cff)

## 라이선스

[MIT](LICENSE). OpenPhoneUse는 독립 프로젝트예요. OpenAI, Anthropic, xAI, Google, Samsung과 제휴하거나 보증받지 않았어요. 본인 계정으로, 본인 책임 아래 써 주세요.
