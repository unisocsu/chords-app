#include "RealtimeChordsAnalyzer.h"
#include <sstream>

std::string RealtimeChordsAnalyzer::processMicrophoneBuffer(const std::vector<short>& audioBuffer) {
    if (audioBuffer.empty()) return "[]";

    // לוגיקה לניתוח בזמן אמת מהמיקרופון
    std::string detectedChord = "C";
    
    std::ostringstream jsonStream;
    jsonStream << "{\"chord\":\"" << detectedChord << "\"}";
    return jsonStream.str();
}
