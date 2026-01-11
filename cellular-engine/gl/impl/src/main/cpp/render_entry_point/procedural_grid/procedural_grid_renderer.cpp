#include <jni.h>

#include "procedural_grid_renderer.h"

namespace render_entry_point {

    const static uint32_t CHUNK_SIZE = 256;

    const static std::string U_PROJ_TRANS = std::string("u_projTrans");
    const static std::string U_VIEW_PORT = std::string("u_viewport");
    const static std::string U_CELL_SIZE = std::string("u_cellSize");
    const static std::string U_LINE_THICKNESS = std::string("u_lineThickness");
    const static std::string U_CAMERA_ZOOM = std::string("u_cameraZoom");
    const static std::string U_CAMERA_OFFSET = std::string("u_cameraOffset");
    const static std::string U_LINE_COLOR = std::string("u_lineColor");

    void ProceduralGridRenderer::draw(
            open_gl::OrthographicCamera* ortho_camera,
            open_gl::FullScreenQuad* full_screen_quad,
            open_gl::ShaderProgram* shader_program,
            int32_t line_color_int_bits
    ) {
        float zoom = ortho_camera->get_zoom();
        float cell_size = 0.0f;
        float line_thickness = 0.0f;
        if (zoom <= 0.1f) {
            cell_size = 1.0f;
            line_thickness = 0.1f;
        } else if (zoom > 0.1f && zoom < 0.8f) {
            cell_size = CHUNK_SIZE;
            line_thickness = 1.0f;
        }

        if (cell_size == 0.0f) return;

        shader_program->set_uniform_proj_mat(U_PROJ_TRANS, ortho_camera->get_combined());
        shader_program->set_uniform_2f(U_VIEW_PORT, ortho_camera->get_viewport_width(), ortho_camera->get_viewport_height());
        shader_program->set_uniform_f(U_CELL_SIZE, cell_size);
        shader_program->set_uniform_f(U_LINE_THICKNESS, line_thickness);
        shader_program->set_uniform_f(U_CAMERA_ZOOM, ortho_camera->get_zoom());
        shader_program->set_uniform_2f(U_CAMERA_OFFSET, ortho_camera->get_camera_x(), ortho_camera->get_camera_y());
        shader_program->set_uniform_4f(U_LINE_COLOR, utils::color_int_bits_to_rgba(line_color_int_bits));

        full_screen_quad->draw();
    }

}




extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_render_1entry_1point_ProceduralGridRendererImpl_draw(
        JNIEnv *env, jobject thiz,
        jlong handle,
        jlong ortho_camera_handle, jlong full_screen_quad_handle, jlong shader_program_handle,
        jint line_color_jint_bits
) {
    auto* renderer = reinterpret_cast<render_entry_point::ProceduralGridRenderer*>(handle);

    auto* ortho_camera = reinterpret_cast<open_gl::OrthographicCamera*>(ortho_camera_handle);
    auto* full_screen_quad = reinterpret_cast<open_gl::FullScreenQuad*>(full_screen_quad_handle);
    auto* shader_program = reinterpret_cast<open_gl::ShaderProgram*>(shader_program_handle);

    renderer->draw(ortho_camera, full_screen_quad, shader_program, line_color_jint_bits);
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_gl_render_1entry_1point_ProceduralGridRendererImpl_create(
        JNIEnv *env, jobject thiz
) {
    return reinterpret_cast<jlong>(new render_entry_point::ProceduralGridRenderer());
}

extern "C"
JNIEXPORT void JNICALL
Java_com_calmperson_impl_gl_render_1entry_1point_ProceduralGridRendererImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto *obj = reinterpret_cast<render_entry_point::ProceduralGridRenderer*>(handle);
    delete obj;
}