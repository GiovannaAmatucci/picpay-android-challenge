package com.giovanna.amatucci.desafio_android_picpay.presentation.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import coil.compose.SubcomposeAsyncImage
import com.giovanna.amatucci.desafio_android_picpay.R
import com.giovanna.amatucci.desafio_android_picpay.domain.model.UserInfo
import com.giovanna.amatucci.desafio_android_picpay.ui.theme.AppTheme

@Composable
fun ContactItem(userInfo: UserInfo) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = AppTheme.dimens.paddingExtraLarge,
                vertical = AppTheme.dimens.paddingMedium
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        userInfo.apply {
            SubcomposeAsyncImage(
                model = img,
                loading = { CircularProgressIndicator(modifier = Modifier.scale(AppTheme.dimens.avatarLoading)) },
                contentDescription = stringResource(R.string.contact_avatar_description, name),
                modifier = Modifier
                    .size(AppTheme.dimens.iconAvatarSize)
                    .clip(CircleShape)
            )
            Column(modifier = Modifier.padding(start = AppTheme.dimens.paddingLarge)) {
                Text(
                    text = stringResource(R.string.contact_username_format, username),
                    color = MaterialTheme.colorScheme.onBackground,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = name,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}