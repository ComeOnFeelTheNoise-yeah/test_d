# 1. 최소 버전 설정
cmake_minimum_required(VERSION 3.22.1)

# 2. 프로젝트 이름 선언 (이게 없어서 경고가 떴습니다)
project("groot_native")

# 3. 라이브러리 추가 및 파일 경로 지정
# 소스 파일 경로를 src/main/cpp/native-lib.cpp 로 정확히 잡아줘야 합니다.
add_library(
        native-lib
        SHARED
        src/main/cpp/native-lib.cpp
)

# 4. 로그 라이브러리 연결
find_library(log-lib log)
target_link_libraries(native-lib ${log-lib})