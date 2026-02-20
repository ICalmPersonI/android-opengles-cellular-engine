#ifndef CELLULARAUTOMATON_TEXT_BUILDER_H
#define CELLULARAUTOMATON_TEXT_BUILDER_H

#include <string>
#include "font16x16.h"

struct TextBuilder {

    static std::pair<uint8_t*, uint32_t> build(const std::string& str) {
        auto data = str.data();
        auto len = static_cast<int>(strlen(data));

        auto* text_buffer = new uint8_t[FONT_16x16_WIDTH * FONT_16x16_HEIGHT * len];
        int text_buffer_width = FONT_16x16_WIDTH * len;

        int char_size = FONT_16x16_WIDTH * FONT_16x16_HEIGHT;
        auto* char_buffer = new uint8_t[char_size];
        for (int i = 0; i < len; i++) {
            if (data[i] < ' ' || data[i] > '~') continue;

            int offset = (data[i] - ' ') * FONT_16x16_ROW_WIDTH;

            int char_buffer_index = 0;
            for (int j = FONT_16x16_ROW_WIDTH - 2; j >= 0; j -= 2) {
                uint8_t left = font_16x16[offset + j];
                uint8_t right = font_16x16[offset + j + 1];

                for (int sh = 7; sh >= 0; sh--) {
                    char_buffer[char_buffer_index++] = (left >> sh) & 1;
                }
                for (int sh = 7; sh >= 0; sh--) {
                    char_buffer[char_buffer_index++] = (right >> sh) & 1;
                }

            }

            for (int y = 0; y < FONT_16x16_HEIGHT; y++) {
                uint8_t* dst = text_buffer + (y * text_buffer_width + i * FONT_16x16_WIDTH);
                uint8_t* src = char_buffer + y * FONT_16x16_WIDTH;
                memcpy(dst, src, FONT_16x16_WIDTH);
            }
        }

        delete[] char_buffer;

        return { text_buffer, len * FONT_16x16_WIDTH * FONT_16x16_HEIGHT };
    }
};

#endif //CELLULARAUTOMATON_TEXT_BUILDER_H
