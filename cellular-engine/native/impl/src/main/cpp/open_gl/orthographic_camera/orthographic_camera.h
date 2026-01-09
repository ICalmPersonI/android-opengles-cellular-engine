#ifndef CELLULARAUTOMATON_ORTHOGRAPHIC_CAMERA_H
#define CELLULARAUTOMATON_ORTHOGRAPHIC_CAMERA_H

#include <vector>
#include "glm/glm.hpp"
#include "glm/gtc/matrix_transform.hpp"
#include "../../spatial_grid/spatial_grid.h"
#include "../../utils/utils.cpp"

namespace open_gl {

    class OrthographicCamera {

    public:
        constexpr static float MIN_ZOOM = 0.01f;
        constexpr static float MAX_ZOOM = 50.0f;

    private:

        glm::vec2 position = { 0.0f, 0.0f };
        float zoom_value = 1.0f;
        float viewport_width = 1.0f, viewport_height = 1.0f;

        float final_zoom_value = 1.0f;
        float final_viewport_width = 1.0f, final_viewport_height = 1.0f;
        glm::vec2 final_position = { 0.0f, 0.0f };


        glm::mat4 combined = glm::ortho(0.0f, 0.0f, 0.0f, 0.0f, -1.0f, 1.0f);


        [[nodiscard]] glm::mat4 projection() const {
            float hw = final_viewport_width / 2.0f;
            float hh = final_viewport_height / 2.0f;

            float left = final_zoom_value * -hw;
            float right = final_zoom_value * hw;
            float bottom = final_zoom_value * -hh;
            float top = final_zoom_value * hh;

            return glm::ortho(left, right, bottom, top, -1.0f, 1.0f);
        }

        [[nodiscard]] glm::mat4 view() const {
            return glm::translate(glm::mat4(1.0f), glm::vec3(-final_position, 0.0f));
        }

    public:

        void update() {
            final_zoom_value = zoom_value;
            final_viewport_width = viewport_width;
            final_viewport_height = viewport_height;
            final_position = position;

            combined = projection() * view();
        }

        void zoom(float scale_factor) {
            this->zoom_value = utils::coerce_in(zoom_value * scale_factor, MIN_ZOOM, MAX_ZOOM);
        };

        void move(float delta_x, float delta_y) {
            position.x += delta_x * zoom_value;
            position.y -= delta_y * zoom_value;
        };

        void set_to_ortho(float width, float height) {
            viewport_width = width;
            viewport_height = height;
            position = glm::vec2(zoom_value * width / 2.0f, zoom_value * height / 2.0f);
            update();
        }

        void set_position(float x, float y) {
            position.x = x;
            position.y = y;
        }

        void set_viewport(float width, float height) {
            viewport_width = width;
            viewport_height = height;
        }

        [[nodiscard]] float get_zoom() const {
            return final_zoom_value;
        }

        [[nodiscard]] float get_viewport_width() const {
            return final_viewport_width;
        }

        [[nodiscard]] float get_viewport_height() const {
            return final_viewport_height;
        }

        [[nodiscard]] float get_camera_x() const {
            return final_position.x;
        }

        [[nodiscard]] float get_camera_y() const {
            return final_position.y;
        }

        [[nodiscard]] glm::mat4 get_combined() const {
            return combined;
        }

        [[nodiscard]] std::vector<int32_t> get_visible_chunks_bounds() const {
            float hw = final_viewport_width * 0.5f * final_zoom_value;
            float hh = final_viewport_height * 0.5f * final_zoom_value;

            auto min_chunk_x = (int32_t) floor((final_position.x - hw) / spatial_grid::CHUNK_SIZE);
            auto max_chunk_x = (int32_t) floor((final_position.x + hw) / spatial_grid::CHUNK_SIZE);
            auto min_chunk_y = (int32_t) floor((final_position.y - hh) / spatial_grid::CHUNK_SIZE);
            auto max_chunk_y = (int32_t) floor((final_position.y + hh) / spatial_grid::CHUNK_SIZE);

            return { min_chunk_x, max_chunk_x, min_chunk_y, max_chunk_y };
        }

        glm::vec2 unproject(float x, float y) const {
            float ndcX = (2.0f * x) / final_viewport_width - 1.0f;
            float ndcY = 1.0f - (2.0f * y) / final_viewport_height;

            glm::vec4 clip(ndcX, ndcY, 0.0f, 1.0f);

            glm::mat4 inv = glm::inverse(projection() * view());

            glm::vec4 world = inv * clip;

            return glm::vec2(world);
        }
    };
}

#endif
