# CloudLogin — №9 зертханалық жұмыс, 2-нұсқа

## Іске қосу (Windows / Android Studio)
1. ZIP архивін шығарып, Android Studio → File → Open арқылы CloudLogin түбірлік папкасын таңдаңыз.
2. Gradle JDK ретінде JDK 17 немесе 21 таңдаңыз. Android SDK 35 орнатыңыз. Gradle 8.9 қажет. Wrapper JAR архивте жоқ: Settings → Build, Execution, Deployment → Build Tools → Gradle бөлімінде жергілікті Gradle 8.9 таңдаңыз немесе https://gradle.org/releases/ сайтынан 8.9 binary ZIP жүктеп, шығарыңыз. Оның bin/gradle.bat файлы арқылы жоба түбірінде `gradle wrapper --gradle-version 8.9` орындауға болады.
3. https://console.firebase.google.com/ → Create project → Add app → Android. Package name: `kz.edu.lab.cloudlogin`.
4. Android Studio Terminal: `gradle signingReport` (wrapper жасалған болса `./gradlew signingReport`). Debug SHA-1 және SHA-256 мәндерін Firebase → Project settings → Your apps → Add fingerprint арқылы қосыңыз.
5. Firebase → Authentication → Sign-in method → Google → Enable. Project support email таңдаңыз, Save басыңыз.
6. Project settings → Your apps → google-services.json қайта жүктеп, `CloudLogin/app/google-services.json` жолына салыңыз. Gradle Sync жасаңыз. Google Services плагині default_web_client_id ресурсын жасайды.
7. Google Play бейнесі бар эмуляторды немесе Google Play Services орнатылған телефонды таңдаңыз. Run басыңыз. Google аккаунтын таңдаңыз. Firebase Authentication → Users бөлімінен нәтижені тексеріңіз.
8. Аккаунттан шығу және қайта кіруді тексеріңіз. Аккаунтты жою тек осы Firebase жобасындағы тіркелгіні жояды. Google аккаунтының өзі жойылмайды.

## Архитектура
MainActivity → AuthViewModel (StateFlow) → AuthRepository → Credential Manager / Firebase Authentication. Coil профиль фотосын көрсетеді. Firestore немесе Storage пайдаланылмайды; сондықтан олардың Security Rules баптауы бұл нұсқаға қажет емес. Қосымша пароль жинамайды, токенді логқа шығармайды. google-services.json және local.properties Git-ке қосылмайды.

## Тексеру
- Google арқылы кіру: аты, email, фото көрсетілуі және Users бөлімінде аккаунт пайда болуы керек.
- Интернетсіз кіру: қате көрсетіліп, бағдарлама жабылмауы керек.
- Google таңдауын болдырмау: түсінікті хабарлама.
- Шығу: профиль жоғалады; қайта ашқанда кіру экраны.
- Жою: растау диалогы; қажет болса қайта аутентификация; Users бөлімінен аккаунт жоғалады.
- Сессия: қосымшаны қайта ашқанда сақталған аккаунт профилі көрсетіледі.

Нақты Firebase конфигурациясы, Gradle құрастыру және құрылғыдағы сынақ бұл ортада орындалмаған. Есепке нақты скриншоттарды іске қосқаннан кейін қосыңыз. GitHub репозиторийін өз аккаунтыңызда ашып, құпия конфигурациясыз жариялаңыз.
