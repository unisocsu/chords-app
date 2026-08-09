#include "FileLyricsAnalyzer.h"
#include <sstream>
#include <android/log.h>

#define TAG "FileLyricsAnalyzer"
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

// struct whisper_context* FileLyricsAnalyzer::s_whisper_ctx = nullptr;

bool FileLyricsAnalyzer::initModel(const std::string& modelPath) {
    // if (s_whisper_ctx) {
    //     whisper_free(s_whisper_ctx);
    //     s_whisper_ctx = nullptr;
    // }

    // s_whisper_ctx = whisper_init_from_file(modelPath.c_str());
    // if (!s_whisper_ctx) {
    //     LOGE("שגיאה בטעינת מודל Whisper: %s", modelPath.c_str());
    //     return false;
    // }
    return false; // TEMPORARILY DISABLED
}

std::string FileLyricsAnalyzer::processFileChunk(const std::vector<float>& floatPcm) {
    // if (!s_whisper_ctx) return "[]";
    // ... (rest of implementation)
    return "[]"; // TEMPORARILY DISABLED
}

void FileLyricsAnalyzer::release() {
    // if (s_whisper_ctx) {
    //     whisper_free(s_whisper_ctx);
    //     s_whisper_ctx = nullptr;
    // }
}
