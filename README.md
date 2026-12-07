# Java 채팅 프로그램

Java Swing과 TCP Socket으로 구현한 데스크톱 채팅 프로그램입니다. 서버는 여러 클라이언트의 연결을 스레드로 처리하고, Oracle Database에 회원·채팅방·대화 기록을 저장합니다.

## 주요 기능

- 회원가입, 아이디·닉네임 중복 확인, 로그인, 아이디·비밀번호 변경
- 프로필 사진 등록·수정과 사용자 검색
- 로비 채팅, 채팅방 생성·참여, 1:1 대화와 초대
- 지역·주제별 채팅 검색, 과거 대화 조회
- 이미지·이모티콘 전송, 글꼴·말풍선·배경 변경
- 관리자 사용자 관리·접속 차단·채팅방 및 로그 관리
- Daum 우편번호 주소 검색, OpenWeatherMap 날씨 표시

## 구성과 기술

| 폴더 | 내용 |
| --- | --- |
| `server/src` | 소켓 서버, 요청 처리, DAO, Oracle 연동 |
| `client/src` | Swing 화면, 네트워크 송수신, 주소·날씨 연동 |
| `client/emoticons` | 이모티콘 이미지 |
| `image` | 기반 프로젝트의 화면과 구조 설명 이미지 |
| `docs/original-readme.md` | 기반 프로젝트에서 제공한 기존 설명 |

Java 21, AWT/Swing, JavaFX 21.0.8, JDBC(Oracle), JSON-java, Thumbnailator를 사용합니다. Maven/Gradle 없이 서버와 클라이언트를 각각 컴파일합니다.

## 실행 준비

1. JDK 21을 설치하고 `java`, `javac`를 PATH에 등록합니다.
2. Oracle Database를 준비합니다. 소스는 `PROFILE`, `CHAT_ROOMS`, `CHAT_ROOM_MEMBERS`, `CHAT_LOGS`, `BANNED_USERS` 등의 테이블과 `chat_logs_seq` 시퀀스를 참조합니다. 원본 폴더에는 전체 스키마 생성 SQL이 없어 기존 개발 DB의 DDL을 별도로 준비해야 합니다.
3. 아래 외부 라이브러리를 설치합니다. 바이너리는 Git에 포함하지 않습니다.

| 위치 | 필요한 파일 |
| --- | --- |
| `server/lib` | `ojdbc8.jar` |
| `client/lib` | `ojdbc8.jar`, `json-20240303.jar`, `thumbnailator-0.4.8.jar` |
| `client/lib/javafx-sdk-21.0.8` | JavaFX Windows SDK 전체 (`lib`, `bin` 포함) |

JavaFX는 [Gluon](https://gluonhq.com/products/javafx/), Oracle JDBC는 [Oracle](https://www.oracle.com/database/technologies/appdev/jdbc-downloads.html), JSON-java와 Thumbnailator는 각 공식 배포처에서 구할 수 있습니다. 다른 운영체제에서는 해당 운영체제용 JavaFX SDK를 사용하세요.

4. PowerShell에서 아래 환경변수를 설정합니다. 값은 본인 개발 환경에 맞게 입력하세요.

```powershell
$env:CHAT_DB_URL = 'jdbc:oracle:thin:@localhost:1522/xe'
$env:CHAT_DB_USER = 'your_database_user'
$env:CHAT_DB_PASSWORD = 'your_database_password'
$env:OPENWEATHER_API_KEY = 'your_openweather_api_key'
```

`.env.example`은 설정 항목의 예시입니다. 프로그램은 `.env` 파일을 자동으로 읽지 않습니다. 날씨 기능에는 OpenWeatherMap API 키가 필요합니다. 프로필 이미지 저장 위치는 `CHAT_UPLOAD_DIR`로 변경할 수 있으며 기본값은 `uploads/`입니다.

## 빌드와 실행 (Windows PowerShell)

저장소 루트에서 실행합니다.

```powershell
.\build.ps1
```

환경변수를 설정한 터미널에서 서버를 실행합니다.

```powershell
Push-Location server
java -cp 'build;lib/*' Main
Pop-Location
```

별도 터미널에서 필요한 환경변수를 설정하고 클라이언트를 실행합니다. 여러 클라이언트를 실행해 대화를 확인할 수 있습니다.

```powershell
Push-Location client
java --module-path 'lib/javafx-sdk-21.0.8/lib' --add-modules javafx.controls,javafx.swing,javafx.web -cp 'build;lib/*' Main
Pop-Location
```

현재 클라이언트 접속 주소는 `127.0.0.1:9000`입니다. 다른 PC에서 접속하려면 `client/src/app/Application.java`의 서버 주소를 변경하세요. 회원가입 주소 검색 과정에서 `kakao_postcode_server.html`이 생성됩니다.

## 검증 및 현재 범위

- JDK 21과 원본 개발 폴더의 라이브러리로 서버·클라이언트 전체 소스 컴파일을 확인했습니다.
- Oracle 스키마와 실행용 계정이 제공되지 않아 DB 연동 및 실제 채팅 화면 동작은 검증하지 않았습니다.
- 학습용 구현으로 회원 비밀번호를 평문 비교하는 코드가 남아 있습니다. 실제 서비스에 사용하려면 비밀번호 해시, 서버 측 권한 검증 및 암호화 통신을 보완해야 합니다.
- 개인 채팅 로그, DB 계정·비밀번호, API 키, IDE 임시파일 및 외부 SDK는 업로드 대상에서 제외했습니다.

## 기반 프로젝트

기존 Git remote가 가리키는 [hellonayeon/java-chat](https://github.com/hellonayeon/java-chat)을 기반으로 확장한 프로젝트입니다. 기존 문서는 [docs/original-readme.md](docs/original-readme.md)에 보존했습니다. 해당 문서와 `image`의 이미지는 기반 버전의 설명이며 현재 확장 버전과 차이가 있을 수 있습니다.

기반 저장소의 GitHub 메타데이터에는 라이선스가 명시되어 있지 않습니다. 이 저장소에 새 라이선스를 부여하지 않았습니다.
