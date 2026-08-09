cmake_minimum_required(VERSION 3.22.1)
project(chords_app)

# הגדרת תיקיית third_party
set(THIRD_PARTY_DIR ${CMAKE_SOURCE_DIR}/third_party)

# הוספת תיקיות עם קבצי Header
include_directories(
        ${THIRD_PARTY_DIR}/kissfft
)

add_library(
        chord_recognizer
        SHARED
        chord_recognizer.cpp
        FileLyricsAnalyzer.cpp
        FileChordsAnalyzer.cpp
        RealtimeChordsAnalyzer.cpp
        ${THIRD_PARTY_DIR}/kissfft/kiss_fft.c
)

# הוספת ספריות נדרשות
find_library(log-lib log)
target_link_libraries(chord_recognizer ${log-lib})
