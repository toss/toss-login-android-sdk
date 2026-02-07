# 토스 로그인 android-sdk
토스 로그인 Android SDK 를 위한 모노레포입니다.

## 설치 하기

### 요구 사항
토스 로그인 Android SDK를 설치하기 전에 최소 요구 사항을 확인하세요.
- Android 6.0 (API 23) 이상

### 라이브러리 다운로드

jitpack 에 배포되어 있고, 그에 따른 설정이 필요합니다.

1. root settings.gradle.kts 에 다음을 추가합니다.
```kotlin
dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}
```

2. 사용할 앱 build.gradle.kts dependencies 안에 다음을 추가합니다.
```kotlin
dependencies {
    implementation("com.github.toss:toss-android-sdk:2.0.0")
}
```

## 사전 설정

### Redirect URI 설정
토스 로그인 기능을 구현하기 위해서는 리다이렉션(Redirection)을 통해 인가 코드를 받아야 합니다. 이를 위해 `AndroidManifest.xml`에 액티비티(Activity) 설정이 필요합니다. 아래 예제를 참고합니다.
```xml
<activity
    android:name="com.vivarepublica.loginsdk.activity.TossAuthCodeHandlerActivity"
    android:exported="true">

    <intent-filter android:autoVerify="true">
        <action android:name="android.intent.action.VIEW" />

        <category android:name="android.intent.category.BROWSABLE" />
        <category android:name="android.intent.category.DEFAULT" />

        <!-- Redirect URI: "toss{NATIVE_APP_KEY}://oauth" -->
        <data
            android:host="oauth"
            android:scheme="toss${NATIVE_APP_KEY}" />
    </intent-filter>

</activity>
```
새로운 액티비티를 추가하고, name 요소의 값은 `com.vivarepublica.loginsdk.activity.TossAuthCodeHandlerActivity`로 입력합니다.
Android 12(API 31) 이상을 타깃으로 하는 앱인 경우, exported 요소를 반드시 "true"로 선언해야 합니다.
해당 액티비티 하위에 `<intent-filter>` 요소를 추가하고, host와 scheme 요소 값으로 토스 로그인을 위한 Redirect URI를 설정합니다.
scheme 속성의 값은 `toss{NATIVE_APP_KEY}` 형식으로 입력합니다. 예를 들어 앱 키가 "123456789"라면 "toss123456789"를 입력합니다.

### 토스앱 설치 여부 확인
SDK의 AndroidManifest에 `<queries>` 태그가 포함되어 있어, 별도의 설정 없이 `TossLoginController.isLoginAvailable(context)` 함수를 사용할 수 있습니다.

## 시작하기

### 로그인 요청

`TossLoginContract`를 사용하여 토스 로그인을 구현합니다.

```kotlin
class YourActivity : ComponentActivity() {

    private val tossLogin = registerForActivityResult(TossLoginContract()) { result ->
        when (result) {
            is TossLoginResult.Success -> {
                // authCode를 통해 accessToken을 발급받으세요.
                val authCode = result.authCode
            }
            is TossLoginResult.Error -> {
                Log.e("TossLogin", "error: ${result.error}")
            }
            is TossLoginResult.Cancelled -> {
                // 사용자가 취소했어요.
                Log.e("TossLogin", "cancelled")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 토스앱 설치 여부 확인
        if (TossLoginController.isLoginAvailable(this).not()) {
            TossLoginController.moveToPlaystore(this)
            return
        }

        // 로그인 실행
        tossLogin.launch(
            TossLoginParams(
                appKey = "{NATIVE_APP_KEY}",
                policy = "CHANGE_PERSONAL_INFO",  // optional
                loggingEnabled = true,             // optional, default false
            )
        )
    }
}
```
