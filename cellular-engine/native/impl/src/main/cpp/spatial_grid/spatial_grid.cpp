#include <jni.h>
#include <string>
#include "spatial_grid.h"
#include <android/log.h>

namespace spatial_grid {

    void SpatialGrid::put(uint32_t x, uint32_t y, uint8_t value) {
        uint32_t chunk_x = x >> CHUNK_SIZE_LOG2;
        uint32_t chunk_y = y >> CHUNK_SIZE_LOG2;
        if (chunk_x >= width_in_chunks || chunk_y >= width_in_chunks) {
            std::string msg("Coordinates (x=" + std::to_string(x) + ", y=" + std::to_string(y) + " are out of bounds.");
            __android_log_print(ANDROID_LOG_ERROR, &TAG, "%s", msg.c_str());
            return;
        }

        uint32_t chunks_index = chunk_y * width_in_chunks + chunk_x;
        is_dirty[chunks_index] = true;

        uint32_t cell_index = y * width + x;

        chunks[cell_index] = value;
    }

    void SpatialGrid::put(uint32_t chunk_x, uint32_t chunk_y, const uint8_t* chunk) {
        if (chunk_x > width_in_chunks || chunk_y > width_in_chunks) {
            std::string msg("Coordinates (chunk_x=" + std::to_string(chunk_x) + ", chunk_y=" + std::to_string(chunk_y) + " are out of bounds.");
            __android_log_print(ANDROID_LOG_ERROR, &TAG, "%s", msg.c_str());
            return;
        }

        uint32_t chunks_index = chunk_y * width_in_chunks + chunk_x;
        is_dirty[chunks_index] = true;

        uint32_t chunk_offset = chunks_index << FLAT_CHUNK_SIZE_LOG2;

        for (uint32_t i = 0; i < FLAT_CHUNK_SIZE; i++) {
            if (chunk[i] != EMPTY_CELL_VALUE) {
                chunks[chunk_offset + i] = chunk[i];
            }
        }
    }

    void SpatialGrid::replace_with(SpatialGrid* src) {
        memcpy(chunks, src->chunks, flat_size);
        memcpy(is_dirty, src->is_dirty, flat_size_in_chunks);
    }

    void SpatialGrid::merge(SpatialGrid *src) {
        std::swap(chunks, src->chunks);
        /*
        for (int i = 0; i < flat_size_in_chunks; i++) {
            is_stable_buffer_src[i] = true;
            if (is_dirty_buffer_dst[i]) {
                is_stable_buffer_src[i] = false;
                is_dirty_buffer_src[i] = true;
            }
        }
         */
    }

    void SpatialGrid::clear() {
        memset(chunks, DEFAULT_DEAD_CELL_STATE, flat_size);
        memset(is_dirty, false, flat_size_in_chunks);
    }
}


extern "C" {

JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_create(
        JNIEnv *env, jobject thiz,
        jint width_in_chunks, jint height_in_chunks
) {
    return reinterpret_cast<jlong>(new spatial_grid::SpatialGrid(width_in_chunks, height_in_chunks));
}

extern "C"
JNIEXPORT jint JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_getWidth(
        JNIEnv *env, jobject thiz, jlong handle
) {
    return reinterpret_cast<spatial_grid::SpatialGrid*>(handle)->get_width();
}

extern "C"
JNIEXPORT jlong JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_getChunksPtr(
        JNIEnv *env, jobject thiz,jlong handle
) {
    return reinterpret_cast<jlong>(reinterpret_cast<spatial_grid::SpatialGrid*>(handle)->get_chunks());
}

JNIEXPORT void JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_put(
        JNIEnv *env, jobject thiz, jlong handle, jint x, jint y, jbyte value
) {
    reinterpret_cast<spatial_grid::SpatialGrid*>(handle)->put(x, y, static_cast<uint8_t>(value));
}

JNIEXPORT void JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_putChunk(
        JNIEnv *env, jobject thiz, jlong handle, jint chunk_x, jint chunk_y, jobject chunk_buffer
) {
    auto* chunk = (uint8_t*) env->GetDirectBufferAddress(chunk_buffer);
    reinterpret_cast<spatial_grid::SpatialGrid*>(handle)->put(chunk_x, chunk_y, chunk);
}

JNIEXPORT void JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_replaceWith(
        JNIEnv *env, jobject thiz, jlong dst_handle, jlong src_handle
) {
    auto dst = reinterpret_cast<spatial_grid::SpatialGrid*>(dst_handle);
    auto src = reinterpret_cast<spatial_grid::SpatialGrid*>(src_handle);
    dst->replace_with(src);
}

JNIEXPORT void JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_merge(
        JNIEnv *env, jobject thiz, jlong dst_handle, jlong src_handle
) {
    auto dst = reinterpret_cast<spatial_grid::SpatialGrid*>(dst_handle);
    auto src = reinterpret_cast<spatial_grid::SpatialGrid*>(src_handle);
    dst->merge(src);
}

JNIEXPORT void JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_clear(
        JNIEnv *env, jobject thiz, jlong handle
) {
    reinterpret_cast<spatial_grid::SpatialGrid*>(handle)->clear();
}

JNIEXPORT void JNICALL
Java_com_calmperson_impl_spatial_1grid_SpatialGridImpl_destroy(
        JNIEnv *env, jobject thiz, jlong handle
) {
    auto *obj = reinterpret_cast<spatial_grid::SpatialGrid*>(handle);
    delete obj;
}

}