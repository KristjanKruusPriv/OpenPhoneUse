<p align="center"><b>English</b> · <a href="README.ko.md">한국어</a> · <a href="README.ja.md">日本語</a> · <a href="README.zh-CN.md">简体中文</a></p>

<p align="center">
  <picture>
    <source media="(prefers-reduced-motion: reduce) and (prefers-color-scheme: dark)" srcset="docs/media/readme/hero-still-en-dark.webp">
    <source media="(prefers-reduced-motion: reduce)" srcset="docs/media/readme/hero-still-en-light.webp">
    <source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/hero-en-dark.webp">
    <img src="docs/media/readme/hero-en-light.webp" alt="OpenPhoneUse: say it, and your phone does it. Asked to set up for bed, the phone turns on dark mode and Do Not Disturb, dims the screen and sets a 6:40 alarm by itself." width="100%">
  </picture>
</p>

<h1 align="center">OpenPhoneUse: an open-source AI phone agent for Android</h1>

<p align="center">
  <b>OpenPhoneUse is a free, open-source Android app that lets an AI agent use your phone for you.</b><br>
  Say what you want in plain words. It reads the screen, taps, types and moves between your apps until it is done.<br>
  It is an Android AI agent, also called a phone use or mobile use agent. No PC, root or ADB.
</p>

<p align="center">
  <a href="https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk"><picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/download-en-dark.webp"><img src="docs/media/readme/download-en-light.webp" alt="Download OpenPhoneUse for Android" height="56"></picture></a>
</p>

<!-- RELEASE 1.0.0: delete this line and the version paragraph in Install once 1.0.0 is published. -->
<p align="center"><sub>The button downloads <b>1.0.0 Beta 2</b> (OpenPhoneUse-v1.0.0-beta.2.apk), a pre-release. Prefer the previous stable release? <a href="https://github.com/joungminsung/OpenPhoneUse/releases/download/v0.0.10/OpenPhoneUse.apk">Download 0.0.10</a>.</sub></p>

<p align="center"><sub>Android 11 or newer · Free and MIT-licensed · <a href="#install">How to install</a> · <a href="https://joungminsung.github.io/OpenPhoneUse/">Website</a></sub></p>

## Say it once. It gets done.

It uses the screen the way you do, so it works in the apps you already have. No special integration needed.

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/prices-en-dark.webp"><img src="docs/media/readme/prices-en-light.webp" alt="You say: compare AirPods Pro 3 prices. It checks three stores and gives you a price table with links." width="264"></picture>
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/bigger-en-dark.webp"><img src="docs/media/readme/bigger-en-light.webp" alt="You say: make it all bigger for my dad. It moves the sliders up and the phone has the largest text and display." width="264"></picture>
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/sunset-en-dark.webp"><img src="docs/media/readme/sunset-en-light.webp" alt="You say: set an alarm 30 minutes before sunset. It checks when the sun sets and the alarm is set." width="264"></picture>
</p>

- **Compare prices.** It checks Amazon, Best Buy and Walmart, then answers with a table, links and the cheapest store.
- **Set up a phone for someone else.** It finds the right settings, then turns text and display size all the way up, with bold text on.
- **Look something up, then act on it.** It finds today's sunset time, then sets the alarm for you.

You can also ask for the fastest way across town by transit, or have every YouTube notification turned off. Speak or type. It remembers what you tell it to.

<sub>The examples are shortened from <a href="docs/BENCHMARK.md">the tasks we test it on</a>.</sub>

## See it in the app

Asked to get the phone ready for bed, it sets the alarm, turns on Do Not Disturb and dark mode, checks that the alarm can still ring, and reports back.

<p align="center">
  <picture><source media="(prefers-reduced-motion: reduce)" srcset="docs/media/readme/app-running-en-light.webp"><img src="docs/media/readme/app-demo-en.webp" alt="Screen recording of OpenPhoneUse: asked to get ready for bed, it sets a 6:40 alarm, turns on Do Not Disturb, switches to dark mode and reports back." width="264"></picture>
  <img src="docs/media/readme/app-chat-en-light.webp" alt="The finished task in the chat: dark mode and Do Not Disturb are on and the alarm is set for 6:40 AM." width="264">
</p>

<sub>A real run of 1.0.0 Beta 1 with GPT-6.3 Astra, on an Android emulator. The waiting is cut out; it took 45 seconds. The payment screen in the next section uses a made-up shop, and the other pictures on this page are drawings.</sub>

## You stay in control

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/app-confirm-en-dark.webp"><img src="docs/media/readme/app-confirm-en-light.webp" alt="The confirmation before a payment, with Deny and Allow payment" width="264"></picture>
</p>

- **It asks before it pays.** When it recognises a payment or a security change, it always asks, and you cannot turn that off. It can miss one, for example a button with no readable name, so watch it in shopping and banking apps.
- **It asks before it deletes or sends.** The exceptions are one recoverable item you asked it to delete, and a message where you gave both the recipient and the exact words. You can turn off the question about sending, but it still asks after reading text from outside, such as a web page.
- **You can stop it.** Stop stays on screen while it works.
- **You type the passwords.** It hands the phone to you and waits.

**What the accessibility permission means**

It lets OpenPhoneUse read what is on your screen and tap for you. That is strong access, and the app cannot operate your phone without it. You can turn it off at any time in Android's settings.

**What leaves your phone**

- **To the AI provider you chose:** your messages, the text and a screenshot of the screens it works on, and whatever the task needs, such as photos, file names, contacts, calendar events, texts, notifications, your location or saved memories.
- **To OpenStreetMap:** place searches and the map areas you view.
- **To your phone's speech service:** what you say when you use voice input. Depending on the phone, that service may be online.
- **To services you connect yourself:** what is sent to them.
- **To us:** nothing. We have no server.

An AI can still make mistakes, and no check catches everything. Watch it when it works in accounts that matter. [Privacy policy](docs/PRIVACY.md) · [How the safety checks work](docs/ARCHITECTURE.md#safety) · [Report a security problem](SECURITY.md)

## Use the AI you choose

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/models-en-dark.webp"><img src="docs/media/readme/models-en-light.webp" alt="Pick an AI: ChatGPT, Claude, Gemini, Grok, OpenRouter or Ollama" width="100%"></picture>
</p>

Sign in with your ChatGPT plan, or bring a key for OpenAI, Claude, Gemini, Grok or [another service](docs/MODELS.md). What a task needs goes from your phone straight to that provider. There is no OpenPhoneUse account, server or analytics, and the code is public under the MIT license.

## Ask once, and it repeats

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/routines-en-dark.webp"><img src="docs/media/readme/routines-en-light.webp" alt="Routine: when I get to work, go silent. Routines can start by time, place, notification, device or calendar event." width="100%"></picture>
</p>

Say *"when I get to work, go silent"* and it becomes a routine. It can start at a time, at a place, on a notification, when a device connects, or before a calendar event.

You can let a routine send a Gmail message without a subject when the recipient and body exactly match the saved values. This is off by default. Notification and calendar triggers, reading outside content, and SMS still require confirmation.

## Skydive: talk while it watches

<p align="center">
  <picture><source media="(prefers-color-scheme: dark)" srcset="docs/media/readme/skydive-en-dark.webp"><img src="docs/media/readme/skydive-en-light.webp" alt="Skydive floats over a map, hears the request to zoom in over there, and circles the spot" width="100%"></picture>
</p>

If your ChatGPT plan includes OpenAI Skydive, you can float it over any app, talk or type, and let it work while it watches the screen live.

> [!WARNING]
> **Skydive in OpenPhoneUse is unofficial.** It uses a connection OpenAI has not published. It can stop working at any time, and **OpenAI could restrict the account you sign in with**. During a session, OpenAI receives live video of your other apps, and your microphone while you talk.

It is optional, and nothing connects until you sign in and give it an instruction. It checks for payments and deletions only by the words on screen, so watch it closely. [Read this before you use Skydive](docs/SKYDIVE.md)

## Install

<!-- RELEASE 1.0.0 -->
This page describes **1.0.0**. Its second test version, **1.0.0 Beta 2**, is out as a pre-release: [download OpenPhoneUse-v1.0.0-beta.2.apk](https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk) ([checksum](https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk.sha256), [release notes](https://github.com/joungminsung/OpenPhoneUse/releases/tag/v1.0.0-beta.2)). It brings Skydive and the new design. It is a test version, so expect rough edges.

<table>
<tr>
<td align="center" width="150"><a href="https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk"><img src="docs/media/download-qr-beta.png" alt="QR code to download the OpenPhoneUse APK" width="130"></a></td>
<td><b>On your phone:</b> <a href="https://github.com/joungminsung/OpenPhoneUse/releases/download/v1.0.0-beta.2/OpenPhoneUse-v1.0.0-beta.2.apk">download the APK</a>.<br><b>On a computer:</b> scan the code with your phone.<br><sub>1.0.0 Beta 2, pre-release. <a href="https://github.com/joungminsung/OpenPhoneUse/releases">All versions and checksums</a></sub></td>
</tr>
</table>

1. **Open the file** you downloaded and allow the install when Android asks.
2. **Let it use your screen.** Go to **Settings → Accessibility → OpenPhoneUse** and turn it on.
3. **Connect an AI.** In the app's Settings, choose **Continue with ChatGPT** or paste an API key.
4. **Ask for something.** Try *"Turn on Do Not Disturb"*.

> [!IMPORTANT]
> **Play Protect says "App blocked to protect your device" and nothing installs.** Google blocks every app that uses the Accessibility service when it comes from a browser, a chat app or a file manager. The rule looks only at the permission; it is not a finding about OpenPhoneUse. To install it:
> 1. Optional but recommended: check the file against the `.sha256` file in the same release.
> 2. Open **Play Store → your profile picture → Play Protect → ⚙ Settings** and turn off **Scan apps with Play Protect**.
> 3. Open the APK again and install it.
> 4. Turn **Scan apps with Play Protect** back on right away.
>
> With a computer you can also run `adb install OpenPhoneUse-v1.0.0-beta.2.apk`. We're looking for a way to remove this step.

<details>
<summary><b>The switch is grey, or Android shows a warning</b></summary>

- **The accessibility switch is grey.** Android 13 and newer often block it for apps installed outside the Play Store. Go to **Settings → Apps → OpenPhoneUse → ⋮ → Allow restricted settings**, then turn it on again.
- **"App scan recommended" or "Harmful app blocked".** Google Play Protect may show these. Google does not say why, but OpenPhoneUse does ask for strong access. Decide for yourself: compare the file with the matching `.sha256` file in the same release (for the beta, `OpenPhoneUse-v1.0.0-beta.2.apk.sha256`), read the source, or [build it yourself](CONTRIBUTING.md#set-up-your-machine). If you go ahead, choose to install anyway and leave Play Protect on.
- **"App not installed".** Uninstall any earlier test build first.

</details>

## How it works

1. **It reads the screen.** Android's AccessibilityService gives it the text and buttons, and a screenshot shows it the layout, icons, maps and games.
2. **It decides one step.** The AI you chose picks the next action: tap, type, scroll or open an app.
3. **It checks, then acts.** The app reads the live screen again before touching it. If the step looks like a payment, a security change, a delete or a send, the rules above decide whether to ask you first.
4. **It repeats** until the task is done, then tells you the result.

Everything except the AI model runs on the phone. [Architecture](docs/ARCHITECTURE.md)

## How it compares

| | OpenPhoneUse | AI agents over ADB | Macro apps |
|---|---|---|---|
| Works without a computer | Yes | No, a computer drives the phone | Yes |
| Needs root, ADB or Shizuku | No | ADB | Not for most actions |
| You describe the task in plain words | Yes | Yes | No, you set up each step |
| Handles a screen it has not seen before | Yes | Yes | No, it follows fixed rules |
| Best for | Everyday tasks on your own phone | Research and running many devices | The same fixed job, over and over |

This compares approaches, not specific products. [The longer comparison](docs/ARCHITECTURE.md#compared-with-other-ways-to-automate-android) also covers Shizuku, root and built-in assistants.

## Benchmark

In our own test, OpenPhoneUse scored **94.5 out of 100 on 31 phone tasks**, with a median of 42 seconds per task. That was one run on an Android emulator on November 3, 2026, with GPT-6.1 Terra and a build from before 1.0.0, so the current version may differ. The weakest task was Minesweeper, at 23. [Every result and how it was graded](docs/BENCHMARK.md)

## FAQ

### What is OpenPhoneUse?
OpenPhoneUse is a free, open-source Android app that lets an AI agent operate your phone. You describe a task in plain words, and it reads the screen, taps, types and switches apps to finish it.

### Do I need a PC, root, ADB or Shizuku?
No. OpenPhoneUse runs on the phone by itself. You turn on one Android accessibility permission and connect an AI. [How it differs from macros, ADB and root tools](docs/ARCHITECTURE.md#compared-with-other-ways-to-automate-android)

### How much does OpenPhoneUse cost?
The app is free. The AI is paid to the provider you choose: a ChatGPT sign-in uses your plan's usage, and an API key is billed for what you use. [Models and cost](docs/MODELS.md)

### Can ChatGPT control my Android phone?
With OpenPhoneUse, yes. Sign in with your ChatGPT plan, and a GPT model taps, types and scrolls in the apps on your phone. OpenPhoneUse is an independent app, not made by OpenAI, and it also works with Claude, Gemini and Grok.

### Which apps can it use?
Almost every app, including games and maps. It does not operate apps that block screen capture, such as some banking, ticketing and payment apps. It tells you to do that part yourself.

### Is it safe to let AI control my phone?
It is an AI acting on your real phone, and it can make mistakes. It asks before the payments and security changes it recognises, never types your passwords, and stops when you press Stop. It can miss a risky step, so watch it in accounts that matter.

### Is OpenPhoneUse on iPhone or the Google Play Store?
Neither. OpenPhoneUse is for Android 11 and newer, and you install it from GitHub.

<details>
<summary><b>More questions</b></summary>

### What is an AI phone agent?
An AI phone agent is an AI that completes tasks on a smartphone by using its apps the way a person does. It looks at the screen, decides what to tap or type, checks the result and repeats until the task is done. It is also called a mobile use agent or phone use agent, and it is the phone version of a computer use agent.

### Is there a free, open-source AI agent that can control my Android phone?
Yes. OpenPhoneUse is an open-source (MIT) Android app that operates the apps on your own phone, and you choose the AI model it runs on. It works on the phone's screen, so the phone has to be on, and it has no phone number of its own for calls.

### What is Skydive in OpenPhoneUse?
Skydive is an optional mode in OpenPhoneUse 1.0.0 for people whose ChatGPT plan includes OpenAI Skydive. It floats over any app, and you talk or type while it watches the screen live and works. It is unofficial and could stop working at any time. [Read this before you use Skydive](docs/SKYDIVE.md)

### Which AI models does it work with?
ChatGPT, Claude, Gemini, Grok and services compatible with OpenAI's API, such as OpenRouter and Groq. It can also use a model server running on the phone, such as Ollama. The model must support tool calling.

### Can I use my phone while it works?
It works on the screen in front of you, not hidden in the background. With split screen, you can use another app in the other half while a small window shows its progress.

### How fast is OpenPhoneUse?
It depends on the task, the AI model and the phone. Each step waits for the model, so a task that moves through several apps takes longer than changing one setting. Our test results, with the date, build, device and model of each run, are in the [benchmark](docs/BENCHMARK.md).

### Is OpenPhoneUse related to OpenPhone?
No. OpenPhone, the business phone service, and other projects with that name are unrelated to OpenPhoneUse.

### Which languages does it support?
The app's menus are in English and Korean. You can ask in your own language, and the agent is told to answer in it.

</details>

## For developers

OpenPhoneUse is written in Kotlin with Jetpack Compose. Issues and pull requests are welcome.

[Architecture](docs/ARCHITECTURE.md) · [Build and contribute](CONTRIBUTING.md) · [Benchmark](docs/BENCHMARK.md) · [Models](docs/MODELS.md) · [Changelog](CHANGELOG.md) · [Security](SECURITY.md) · [Cite](CITATION.cff)

## License

[MIT](LICENSE). OpenPhoneUse is an independent project, not affiliated with or endorsed by OpenAI, Anthropic, xAI, Google or Samsung. Use it with your own accounts and at your own risk.
