#include <jni.h>
#include <string>
#include <unistd.h>
#include <sys/socket.h>
#include <netinet/in.h>
#include <arpa/inet.h>
#include <stdio.h>
#include <string.h>

extern "C" JNIEXPORT jboolean JNICALL
Java_com_example_groot_MainActivity_detectFrida(JNIEnv* env, jobject thiz) {

    // 1. Frida 포트 스캔
    struct sockaddr_in sa;
    memset(&sa, 0, sizeof(sa));
    sa.sin_family = AF_INET;
    sa.sin_port = htons(27042);
    inet_aton("127.0.0.1", &sa.sin_addr);

    int sock = socket(AF_INET, SOCK_STREAM, 0);
    if (sock != -1) {
        if (connect(sock, (struct sockaddr*)&sa, sizeof(sa)) == 0) {
            close(sock);
            return JNI_TRUE;
        }
        close(sock);
    }

    // 2. 메모리 맵 스캔
    char line[512];
    FILE* fp = fopen("/proc/self/maps", "r");
    if (fp) {
        while (fgets(line, sizeof(line), fp)) {
            if (strstr(line, "frida") || strstr(line, "re.frida.server")) {
                fclose(fp);
                return JNI_TRUE;
            }
        }
        fclose(fp);
    }

    return JNI_FALSE;
}