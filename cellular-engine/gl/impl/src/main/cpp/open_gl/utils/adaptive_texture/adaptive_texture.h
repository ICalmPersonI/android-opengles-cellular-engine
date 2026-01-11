#ifndef CELLULARAUTOMATON_ADAPTIVE_TEXTURE_H
#define CELLULARAUTOMATON_ADAPTIVE_TEXTURE_H

#include <string>
#include <functional>
#include "../../utils/spatial_object_allocator/spatial_object_allocator.h"
#include "../../texture/texture.h"

namespace open_gl {

    template<typename TextureBuffer>
    class AdaptiveTexture {
        utils::SpatialObjectAllocator<TextureBuffer> buffer_allocator;
        utils::SpatialObjectAllocator<Texture> texture_allocator;

        TextureBuffer* buffer = nullptr;
        Texture* texture = nullptr;

        const std::function<std::unique_ptr<TextureBuffer>(uint64_t id, uint32_t w, uint32_t h)> buffer_creator;
        const std::function<std::unique_ptr<Texture>(uint64_t id, uint32_t w, uint32_t h)> texture_creator;

    public:
        AdaptiveTexture(
                std::function<std::unique_ptr<TextureBuffer>(uint64_t id, uint32_t w, uint32_t h)> buffer_creator,
                std::function<std::unique_ptr<Texture>(uint64_t id, uint32_t w, uint32_t h)> texture_creator
        ) : buffer_creator(buffer_creator), texture_creator(texture_creator) { }

        inline void write() const {
            texture->write(buffer->get_values());
        }

        inline void acquire(uint32_t width_in_pixels, uint32_t height_in_pixels)  {
            buffer = buffer_allocator.acquire(
                    width_in_pixels, height_in_pixels, buffer_creator
            );
            texture = texture_allocator.acquire(
                    buffer->get_width(), buffer->get_height(), texture_creator
            );
        }

        inline void release() {
            if (buffer != nullptr && !buffer_allocator.release(buffer)) {
                throw std::runtime_error("Unable to release texture_buffer with id=" + std::to_string(buffer->get_id()));
            }

            if (texture != nullptr && !texture_allocator.release(texture)) {
                throw std::runtime_error("Unable to release texture with id=" + std::to_string(texture->get_id()));
            }
        }

        [[nodiscard]] inline bool equals(uint32_t width_in_pixels, uint32_t height_in_pixels) const {
            if (texture == nullptr || buffer == nullptr) return false;
            return buffer->get_width() == width_in_pixels && buffer->get_height() == height_in_pixels;
        }

        [[nodiscard]] inline Texture* get_texture() const {
            return texture;
        }

        [[nodiscard]] inline TextureBuffer* get_buffer() const {
            return buffer;
        }
    };

}

#endif //CELLULARAUTOMATON_ADAPTIVE_TEXTURE_H
