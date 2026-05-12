package hsflensburg.smartcook.backend.user.mapper

import hsflensburg.smartcook.backend.recipe.mapper.toDto
import hsflensburg.smartcook.backend.user.User as UserEntity
import hsflensburg.smartcook.dto.UserDTO

fun UserEntity.toDto(): UserDTO =
    UserDTO(
        id = this.id!!.toString(),
        username = this.username,
        email = this.email,
        role = this.role,
        avatarUrl = this.avatarUrl,
    )