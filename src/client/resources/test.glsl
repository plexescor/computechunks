#version 430

layout(local_size_x = 1, local_size_y = 1, local_size_z = 1) in;

layout(std430, binding = 14) buffer ChunkPos
{
    float chunkX;
    float chunkZ;
};

layout(std430, binding = 15) buffer Result
{
    float result;
};

void main() {
    result = chunkX * chunkZ;
}