#include <jni.h>
#include <cmath>
#include "simulation_renderer.h"
#include <android/log.h>


namespace render_entry_point {

    const static std::string U_PROJ_TRANS = std::string("u_projTrans");
    const static std::string U_COLOR_LUT_TEXTURE = std::string("u_colorLutTexture");
    const static std::string U_COLOR_INDICES_TEXTURE = std::string("u_colorIndicesTexture");
    const static std::string U_OFFSET = std::string("u_offset");
    const static std::string U_SIZE = std::string("u_size");

    const static int COLOR_INDICES_TEXTURE_BIND_INDEX = 1;
    const static int COLOR_LUT_TEXTURE_BIND_INDEX = 2;

    void SimulationRenderer::draw(
            open_gl::OrthographicCamera *ortho_camera, open_gl::UnitQuad* unit_quad, open_gl::ShaderProgram* shader_program,
            open_gl::Texture* color_indices_texture,
            int32_t left, int32_t top, int32_t right, int32_t bottom, int32_t chunk_size,
            int32_t min_chunk_x, int32_t max_chunk_x, int32_t min_chunk_y, int32_t max_chunk_y,
            const std::vector<uint8_t>& cell_colors
    ) {
        lookup_color_texture.get_color_texture()->bind(COLOR_LUT_TEXTURE_BIND_INDEX);
        lookup_color_texture.update(cell_colors);

        shader_program->set_uniform_proj_mat(U_PROJ_TRANS, ortho_camera->get_combined());
        shader_program->set_uniform_i(U_COLOR_INDICES_TEXTURE, COLOR_INDICES_TEXTURE_BIND_INDEX);
        shader_program->set_uniform_i(U_COLOR_LUT_TEXTURE, COLOR_LUT_TEXTURE_BIND_INDEX);

        color_indices_texture->bind(COLOR_INDICES_TEXTURE_BIND_INDEX);

        region_iterator.begin(min_chunk_x, min_chunk_y, max_chunk_x, max_chunk_y);

        while (true) {
            std::optional<utils::GreedyRegionIterator::Region> opt_region = region_iterator.next();
            if (!opt_region.has_value()) return;

            auto region = opt_region.value();
            const int32_t region_start_x = region.start_x, region_start_y = region.start_y;
            const int32_t region_width_in_chunks = region.width;
            const int32_t region_height_in_chunks = region.height;

            int32_t x_offset = (left + region_start_x) * chunk_size;
            int32_t y_offset = (bottom + region_start_y) * chunk_size;
            uint32_t width = region_width_in_chunks * chunk_size;
            uint32_t height = region_height_in_chunks * chunk_size;
            shader_program->set_uniform_2f(U_OFFSET, float(x_offset), float(y_offset));
            shader_program->set_uniform_2f(U_SIZE, float(width), float(height));

            auto tex_width = static_cast<float>((right - left + 1) * chunk_size);
            auto tex_height = static_cast<float>((top - bottom + 1) * chunk_size);

            auto tex_offset_x = static_cast<float>((region_start_x) * chunk_size) / tex_width;
            auto tex_offset_y = static_cast<float>((region_start_y) * chunk_size) / tex_height;

            auto tex_scale_x = static_cast<float>(width) / tex_width;
            auto tex_scale_y = static_cast<float>(height) / tex_height;

            shader_program->set_uniform_2f("u_texOffset", tex_offset_x, tex_offset_y);
            shader_program->set_uniform_2f("u_texScale", tex_scale_x, tex_scale_y);

            unit_quad->draw();
        }

        /*
        int32_t x_offset = left << CHUNK_SIZE_LOG2;
        int32_t y_offset = bottom << CHUNK_SIZE_LOG2;
        shader_program->set_uniform_2f(U_OFFSET, float(x_offset), float(y_offset));
        shader_program->set_uniform_2f(U_SIZE, float(width), float(height));

        unit_quad->draw();
         */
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
Java_com_calmperson_impl_gl_render_1entry_1point_SimulationRendererImpl_draw(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jlong ortho_camera_handle, jlong unit_quad_handle, jlong shader_program_handle,
        jlong color_indices_texture_handle,
        jint left, jint top, jint right, jint bottom, jint chunk_size,
        jint min_chunk_x, jint max_chunk_x, jint min_chunk_y, jint max_chunk_y,
        jintArray cell_colors_int_bits
) {
    auto* renderer = reinterpret_cast<render_entry_point::SimulationRenderer*>(handle);

    auto* ortho_camera = reinterpret_cast<open_gl::OrthographicCamera*>(ortho_camera_handle);
    auto* unit_quad = reinterpret_cast<open_gl::UnitQuad*>(unit_quad_handle);
    auto* shader_program = reinterpret_cast<open_gl::ShaderProgram*>(shader_program_handle);
    auto* color_indices_texture = reinterpret_cast<open_gl::Texture*>(color_indices_texture_handle);
    const std::vector<uint8_t>& cell_colors_vector = jint_color_array_to_uint8_color_vector(env, cell_colors_int_bits);

    renderer->draw(
            ortho_camera, unit_quad, shader_program,
            color_indices_texture,
            left, top, right, bottom, chunk_size,
            min_chunk_x, max_chunk_x, min_chunk_y, max_chunk_y,
            cell_colors_vector
    );
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_render_1entry_1point_SimulationRendererImpl_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new render_entry_point::SimulationRenderer());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_render_1entry_1point_SimulationRendererImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto* obj = reinterpret_cast<render_entry_point::SimulationRenderer*>(handle);
    delete obj;
}