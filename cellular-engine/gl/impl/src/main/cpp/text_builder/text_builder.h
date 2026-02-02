#ifndef CELLULARAUTOMATON_TEXT_BUILDER_H
#define CELLULARAUTOMATON_TEXT_BUILDER_H

#include <GLES3/gl3.h>
#include "font16x16.h"
#include "../texture/texture.h"

#include <string>

namespace open_gl {

    class TextBuilder {

    public:

        void build(const std::string& str, open_gl::Texture* texture) {
            auto data = str.data();
            auto len = strlen(data);

            auto* char_buffer = new uint8_t[FONT_16x16_WIDTH * FONT_16x16_HEIGHT];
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

                texture->write(i * FONT_16x16_WIDTH, 0, FONT_16x16_WIDTH, FONT_16x16_HEIGHT, char_buffer);
            }

            delete[] char_buffer;
        }

    };
}

#endif //CELLULARAUTOMATON_TEXT_BUILDER_H
