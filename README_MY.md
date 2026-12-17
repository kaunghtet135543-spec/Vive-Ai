# Vive AI APK Project

ဒီ project က သင်ပေးထားတဲ့ Vive AI ဝက်ဆိုက်ကို Android app တစ်ခုထဲကနေ ဖွင့်ပေးတဲ့ WebView app ပါ။ APK ထဲမှာ website source သို့မဟုတ် Gemini API key မထည့်ထားပါဘူး။ App အလုပ်လုပ်ဖို့ အင်တာနက်လိုပါတယ်။

## အရေးကြီးတာ

- APK ထုပ်တာက ဝက်ဆိုက်ရဲ့ login တောင်းတာ၊ API key တောင်းတာကို မဖယ်ရှားပါဘူး။ အဲဒီအပိုင်းက ဝက်ဆိုက်ဘက်က ပြင်ရပါမယ်။
- APK က ဒီလင့်ခ်ကိုဖွင့်ပါတယ်: `https://vive-ai-myanmar-chat.kol714299.chatgpt.site/`
- ဒီ package ထဲမှာ source code ကိုဖတ်လို့ရပြီး API secret မပါပါ။

## ဖုန်းနဲ့ APK ထုတ်ရန်

ဒီ zip ကို GitHub repo အသစ်တစ်ခုထဲတင်ပြီး `Actions` tab ကိုဖွင့်ပါ။ `Build Vive AI APK` workflow ကိုရွေးပြီး `Run workflow` ကိုနှိပ်ပါ။ Build ပြီးနောက် `Vive-AI-APK` artifact ကို download လုပ်ပြီး unzip လုပ်ပါ။ `app-debug.apk` ကိုနှိပ်ပြီး install လုပ်ပါ။

Repository ကို Termux နဲ့တင်နိုင်ပါတယ်။ ZIP ကို Downloads ထဲဖြည်ပြီး project folder ထဲဝင်ကာ Git နဲ့ GitHub repo အသစ်ကိုချိတ်ပါ။ GitHub password ကို command ထဲမထည့်ပါနှင့်; GitHub ရဲ့ ခွင့်ပြုထားတဲ့ sign-in နည်းလမ်းကိုသုံးပါ။

## App details

- App name: Vive AI
- Android min version: Android 6.0 (API 23)
- Website runs in WebView; JavaScript and browser storage are enabled for the chat UI.
- Only HTTPS is allowed inside the app; links to other sites open in the browser.

## Version 1.1

- ဓာတ်ပုံ/Video ဖိုင်ရွေးရန် Android system picker သုံးသည်။ ကင်မရာနှင့် mic ခွင့်ပြုချက်ကို သုံးချိန်မှသာ တောင်းသည်။
- API key ကို APK ထဲ မထည့်ပါ။ ဝက်ဆိုက် server တွင်သာထားပါ။
- Voice chat နှင့် media analysis သည် website၊ Gemini model နှင့် quota ပေါ်မူတည်သည်။



## Version 1.2
- PDF (9 MB), DOCX (5 MB၊ ပင်မစာသားသာ), TXT (500 KB) တင်ပြီး AI မေးနိုင်သည်။ အဟောင်း .doc မပါ။
- Website Builder ရွေး၍ HTML/CSS/JavaScript Preview, Copy code, index.html Download လုပ်နိုင်သည်။ Hosting မလုပ်ပါ။
- APK တွင် Android System WebView အသစ်ရှိပါက HTML ကို system Save As dialog ဖြင့် သင်ရွေးသည့် folder ထဲ သိမ်းနိုင်သည်။
- Local Android SDK/Gradle မရှိသဖြင့် APK build နှင့် ဖုန်းစမ်းသပ်မှု မလုပ်ရသေးပါ။ GitHub Actions ဖြင့် build လုပ်ပြီး စမ်းပါ။
