#include "../../open_gl/texture/texture.h"
//#include "../../spatial_grid/spatial_grid.h"
#include <vector>

class LookupColorTexture {

    open_gl::Texture* color_texture = nullptr;

public:
    open_gl::Texture* get_color_texture() {
        if (color_texture == nullptr) {
            color_texture = new open_gl::Texture(0, 256, 1, GL_RGBA8UI,  GL_RGBA_INTEGER);
            //color_texture = new open_gl::Texture(0, 256, 1, GL_RGBA8, GL_RGBA);
        }
        return color_texture;
    }

    void update(const std::vector<uint8_t>& colors) {
        if ((colors.size() / 4) > color_texture->get_width()) {
            throw std::runtime_error(std::to_string(colors.size()));
        }
        color_texture->write(colors.data());
    }

    ~LookupColorTexture() {
        delete color_texture;
    }
};
