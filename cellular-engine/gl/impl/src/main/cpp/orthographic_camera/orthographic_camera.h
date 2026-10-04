#ifndef CELLULARAUTOMATON_ORTHOGRAPHIC_CAMERA_H
#define CELLULARAUTOMATON_ORTHOGRAPHIC_CAMERA_H

#include <vector>
#include "glm/glm.hpp"
#include "glm/gtc/matrix_transform.hpp"
#include "../../utils/utils.cpp"

namespace open_gl {

    class OrthographicCamera {

    public:
        constexpr static float ZOOM_MIN_VALUE = 0.01f;

        constexpr static float MIN_VIEWPORT_WIDTH = 1.0f;
        constexpr static float MAX_VIEWPORT_WIDTH = 7680.0f;

        constexpr static float MIN_VIEWPORT_HEIGHT = 1.0f;
        constexpr static float MAX_VIEWPORT_HEIGHT = 7680.0f;

    private:

        glm::vec4 bounds = { -FLT_MAX, -FLT_MAX, FLT_MAX, FLT_MAX };
        glm::vec2 position = { 0.0f, 0.0f };
        float max_zoom_value = 1.0f;
        float zoom_value = 1.0f;
        float viewport_width = 1.0f, viewport_height = 1.0f;

        glm::vec4 final_bounds = { -FLT_MAX, -FLT_MAX, FLT_MAX, FLT_MAX };
        glm::vec2 final_position = { 0.0f, 0.0f };
        float final_max_zoom_value = 1.0f;
        float final_zoom_value = 1.0f;
        float final_viewport_width = 1.0f, final_viewport_height = 1.0f;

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
            final_bounds = glm::vec4(bounds);
            final_max_zoom_value = max_zoom_value;
            final_zoom_value = utils::coerce_in(zoom_value, ZOOM_MIN_VALUE, final_max_zoom_value);
            final_viewport_width = utils::coerce_in(viewport_width, MIN_VIEWPORT_WIDTH, MAX_VIEWPORT_WIDTH);
            final_viewport_height = utils::coerce_in(viewport_height, MIN_VIEWPORT_HEIGHT, MAX_VIEWPORT_HEIGHT);
            final_position = glm::clamp(
                    position,
                    glm::vec2(final_bounds.x, final_bounds.y),
                    glm::vec2(final_bounds.z, final_bounds.w)
            );

            combined = projection() * view();
        }

        float zoom(float scale_factor) {
            this->zoom_value = utils::coerce_in(final_zoom_value * scale_factor, ZOOM_MIN_VALUE, final_max_zoom_value);
            return this->zoom_value;
        }

        void move(float delta_x, float delta_y) {
            float x = final_position.x + delta_x * final_zoom_value;
            float y = final_position.y + delta_y * final_zoom_value;
            set_position(x, y);
        }

        void set_to_ortho(float width, float height) {
            viewport_width = width;
            viewport_height = height;
            update();

            float half_width  = final_zoom_value * final_viewport_width / 2.0f;
            float half_height = final_zoom_value * final_viewport_height / 2.0f;

            position = glm::vec2(half_width, half_height);
            update();
        }

        void set_position(float x, float y) {
            position.x = x;
            position.y = y;
        }

        void set_bounds(float minX, float minY, float maxX, float maxY) {
            bounds = glm::vec4(minX, minY, maxX, maxY);
        }

        void set_max_zoom(float value) {
            max_zoom_value = value;
        }

        void set_zoom(float value) {
            zoom_value = value;
        }

        [[nodiscard]] float get_zoom() const {
            return final_zoom_value;
        }

        [[nodiscard]] float get_max_zoom() const {
            return final_max_zoom_value;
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

        /**
         * @return { min_tile_x, max_tile_x, min_tile_y, max_tile_y }
         */
        [[nodiscard]] glm::vec4 get_visible_tiles(int32_t tile_size) const {
            float hw = final_viewport_width * 0.5f * final_zoom_value;
            float hh = final_viewport_height * 0.5f * final_zoom_value;

            auto min_tile_x = static_cast<int32_t>(floor((final_position.x - hw) / float(tile_size)));
            auto max_tile_x = static_cast<int32_t>(floor((final_position.x + hw) / float(tile_size)));
            auto min_tile_y = static_cast<int32_t>(floor((final_position.y - hh) / float(tile_size)));
            auto max_tile_y = static_cast<int32_t>(floor((final_position.y + hh) / float(tile_size)));

            return { min_tile_x, max_tile_x, min_tile_y, max_tile_y };
        }

        /**
         * @return { world.x, world.y }
         */
        [[nodiscard]] glm::vec2 unproject(float x, float y) const {
            float ndcX = (2.0f * x) / final_viewport_width - 1.0f;
            float ndcY = 1.0f - (2.0f * y) / final_viewport_height;

            glm::vec4 clip(ndcX, ndcY, 0.0f, 1.0f);

            glm::mat4 inv = glm::inverse(projection() * view());

            glm::vec4 world = inv * clip;

            return { world.x, world.y };
        }
    };
}

#endif
