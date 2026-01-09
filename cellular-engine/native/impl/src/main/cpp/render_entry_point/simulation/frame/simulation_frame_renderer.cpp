#include <jni.h>
#include "simulation_frame_renderer.h"

namespace render_entry_point {

    const static float LINE_COLOR_ALPHA = 0.4f;

    const static std::string U_PROJ_TRANS = std::string("u_projTrans");
    const static std::string U_LINE_THICKNESS = std::string("u_lineThickness");
    const static std::string U_LINE_COLOR = std::string("u_lineColor");
    const static std::string U_OFFSET = std::string("u_offset");
    const static std::string U_SIZE = std::string("u_size");

    void SimulationFrameRenderer::draw(
            open_gl::OrthographicCamera* ortho_camera, open_gl::RectFrame* rect_frame, open_gl::ShaderProgram* shader_program,
            int32_t left, int32_t right, int32_t top, int32_t bottom,
            int32_t line_color_int_bits
    ) {
        float line_thickness = std::min(ortho_camera->get_zoom() / open_gl::OrthographicCamera::MAX_ZOOM, 0.1f);
        glm::vec4 line_color = utils::color_int_bits_to_rgba(line_color_int_bits);
        line_color.a = LINE_COLOR_ALPHA;

        shader_program->set_uniform_proj_mat(U_PROJ_TRANS, ortho_camera->get_combined());
        shader_program->set_uniform_f(U_LINE_THICKNESS, line_thickness);
        shader_program->set_uniform_4f(U_LINE_COLOR, line_color);


        int32_t offsetX = left << spatial_grid::CHUNK_SIZE_LOG2;
        int32_t offsetY = bottom << spatial_grid::CHUNK_SIZE_LOG2;
        int32_t width = (right - left + 1) << spatial_grid::CHUNK_SIZE_LOG2;
        int32_t height = (top - bottom + 1) << spatial_grid::CHUNK_SIZE_LOG2;
        shader_program->set_uniform_2f(U_OFFSET, float(offsetX), float(offsetY));
        shader_program->set_uniform_2f(U_SIZE, float(width), float(height));

        rect_frame->draw();
    }
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_render_render_1entry_1point_SimulationFrameRendererImpl_draw(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jlong ortho_camera_handle, jlong rect_frame_handle_long, jlong shader_program_handle,
        jint left, jint right, jint top, jint bottom,
        jint lineColorIntBits
) {
    auto* renderer = reinterpret_cast<render_entry_point::SimulationFrameRenderer*>(handle);

    auto* ortho_camera = reinterpret_cast<open_gl::OrthographicCamera*>(ortho_camera_handle);
    auto* rect_frame = reinterpret_cast<open_gl::RectFrame*>(rect_frame_handle_long);
    auto* shader_program = reinterpret_cast<open_gl::ShaderProgram*>(shader_program_handle);

    renderer->draw(
            ortho_camera, rect_frame, shader_program,
            left, right, top, bottom,
            lineColorIntBits
    );

}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_render_render_1entry_1point_SimulationFrameRendererImpl_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new render_entry_point::SimulationFrameRenderer());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_render_render_1entry_1point_SimulationFrameRendererImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto* obj = reinterpret_cast<render_entry_point::SimulationFrameRenderer*>(handle);
    delete obj;
}