#include <jni.h>
#include <cmath>
#include "simulation_renderer.h"


namespace render_entry_point {
    const static std::string U_PROJ_TRANS = std::string("u_projTrans");
    const static std::string U_COLOR_LUT_TEXTURE = std::string("u_colorLutTexture");
    const static std::string U_COLOR_INDICES_TEXTURE = std::string("u_colorIndicesTexture");
    const static std::string U_OFFSET = std::string("u_offset");
    const static std::string U_SIZE = std::string("u_size");

    const static int COLOR_INDICES_TEXTURE_BIND_INDEX = 1;
    const static int COLOR_LUT_TEXTURE_BIND_INDEX = 2;

    inline std::pair<uint8_t, uint8_t> determine_lod(float zoom) {
        if (zoom < 2) {
            return { 1, spatial_grid::CHUNK_SIZE_LOG2 };
        }

        auto step = (uint8_t) log2(zoom);
        uint8_t chunks_size_log2 = std::max(2, spatial_grid::CHUNK_SIZE_LOG2 - step);
        uint8_t stride = 1 << (spatial_grid::CHUNK_SIZE_LOG2 - chunks_size_log2);
        return { stride, chunks_size_log2 };
    }

    void SimulationRenderer::draw(
            open_gl::OrthographicCamera *ortho_camera, open_gl::UnitQuad* unit_quad,
            open_gl::ShaderProgram* shader_program, spatial_grid::SpatialGrid* spatial_grid,
            int32_t left, int32_t bottom,
            int32_t min_chunk_x, int32_t max_chunk_x, int32_t min_chunk_y, int32_t max_chunk_y,
            const std::vector<uint8_t>& cell_colors
    ) {
        lookup_color_texture.get_color_texture()->bind(COLOR_LUT_TEXTURE_BIND_INDEX);
        lookup_color_texture.update(cell_colors);

        shader_program->set_uniform_proj_mat(U_PROJ_TRANS, ortho_camera->get_combined());
        shader_program->set_uniform_i(U_COLOR_LUT_TEXTURE, COLOR_LUT_TEXTURE_BIND_INDEX);
        shader_program->set_uniform_i(U_COLOR_INDICES_TEXTURE, COLOR_INDICES_TEXTURE_BIND_INDEX);

        region_iterator.begin(min_chunk_x, min_chunk_y, max_chunk_x, max_chunk_y);

        while (true) {
            std::optional<utils::GreedyRegionIterator::Region> opt_region = region_iterator.next();
            if (!opt_region.has_value()) return;

            auto region = opt_region.value();
            const int32_t region_start_x = region.start_x, region_start_y = region.start_y;
            const int32_t region_width_in_chunks = region.width;
            const int32_t region_height_in_chunks = region.height;


            const std::pair<uint8_t, uint8_t> lod_pair = determine_lod(ortho_camera->get_zoom());
            const uint8_t stride = lod_pair.first;
            const uint8_t current_chunk_size_log2 = lod_pair.second;

            const int32_t region_width_in_pixels = region_width_in_chunks << current_chunk_size_log2;
            const int32_t region_height_in_pixels = region_height_in_chunks << current_chunk_size_log2;

            if (!color_indices_texture.equals(region_width_in_pixels, region_height_in_pixels)) {
                color_indices_texture.release();
                color_indices_texture.acquire(region_width_in_pixels, region_height_in_pixels);
            }

            auto src = spatial_grid->get_chunks();
            auto src_width = spatial_grid->get_width();
            color_indices_texture.get_buffer()->write(
                    src, region_start_y, region_start_x,
                    src_width, stride
            );

            color_indices_texture.get_texture()->bind(COLOR_INDICES_TEXTURE_BIND_INDEX);
            color_indices_texture.write();

            int32_t x_offset = (left + region_start_x) << spatial_grid::CHUNK_SIZE_LOG2;
            int32_t y_offset = (bottom + region_start_y) << spatial_grid::CHUNK_SIZE_LOG2;
            uint32_t texture_width = region_width_in_chunks << spatial_grid::CHUNK_SIZE_LOG2;
            uint32_t texture_height = region_height_in_chunks << spatial_grid::CHUNK_SIZE_LOG2;
            shader_program->set_uniform_2f(U_OFFSET, float(x_offset), float(y_offset));
            shader_program->set_uniform_2f(U_SIZE, float(texture_width), float(texture_height));

            unit_quad->draw();
        }
    }
}

std::vector<uint8_t> jint_color_array_to_uint8_color_vector(JNIEnv* env, jintArray arr) {
    std::vector<uint8_t> result;
    if (arr == nullptr) return result;

    jsize len = env->GetArrayLength(arr);
    std::vector<jint> tmp(len);

    env->GetIntArrayRegion(arr, 0, len, tmp.data());

    result.reserve(len);
    for (jint color_jint_bits : tmp) {
        const glm::vec4& color = utils::color_int_bits_to_rgba(static_cast<int32_t>(color_jint_bits));
        result.push_back(int32_t(color[0]) & 0xFF);
        result.push_back(int32_t(color[1]) & 0xFF);
        result.push_back(int32_t(color[2]) & 0xFF);
        result.push_back(int32_t(color[3]) & 0xFF);
    }
    return result;
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_render_render_1entry_1point_SimulationRendererImpl_draw(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jlong ortho_camera_handle, jlong unit_quad_handle, jlong shader_program_handle, jlong spatial_grid_handle,
        jint left, jint bottom,
        jint min_chunk_x, jint max_chunk_x, jint min_chunk_y, jint max_chunk_y,
        jintArray cell_colors_int_bits
) {
    auto* renderer = reinterpret_cast<render_entry_point::SimulationRenderer*>(handle);

    auto* ortho_camera = reinterpret_cast<open_gl::OrthographicCamera*>(ortho_camera_handle);
    auto* unit_quad = reinterpret_cast<open_gl::UnitQuad*>(unit_quad_handle);
    auto* shader_program = reinterpret_cast<open_gl::ShaderProgram*>(shader_program_handle);
    auto* spatial_grid = reinterpret_cast<spatial_grid::SpatialGrid*>(spatial_grid_handle);
    const std::vector<uint8_t>& cell_colors_vector = jint_color_array_to_uint8_color_vector(env, cell_colors_int_bits);

    renderer->draw(
            ortho_camera, unit_quad, shader_program, spatial_grid,
            left, bottom,
            min_chunk_x, max_chunk_x, min_chunk_y, max_chunk_y,
            cell_colors_vector
    );

}


extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_render_render_1entry_1point_SimulationRendererImpl_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new render_entry_point::SimulationRenderer());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_render_render_1entry_1point_SimulationRendererImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto* obj = reinterpret_cast<render_entry_point::SimulationRenderer*>(handle);
    delete obj;
}