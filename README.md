# Key Converter (키 변환기)

두 개의 동심원 원판을 이용해 원키와 변환할 키 사이의 반음 간격을 시각적으로 확인하는 Android 앱입니다.

## 주요 기능

- **동심원 원판**: 12음(30° 분할) 큰 원판(고정) + 작은 원판(즉시 회전, 음 이름 수직 유지)
- **키 선택**: `[ 원키 ] → [ 변환할 키 ]` 영역 선택 후 큰 원판 터치 (기본값 `C → G`)
- **키 변환**: `difference = (target - source) % 12`, `rotation_angle = difference * 30°`
- **설정**: `# (샵)` / `♭ (플랫)` 표기 전환

## GitHub Actions APK 빌드

`main` 브랜치에 푸시하거나 Actions 탭에서 `Build Android APK` 워크플로를 실행하면 단위 테스트 후 Debug/Release APK 아티팩트가 자동 생성됩니다.
