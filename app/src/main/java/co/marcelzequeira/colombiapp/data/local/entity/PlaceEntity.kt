package co.marcelzequeira.colombiapp.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import co.marcelzequeira.colombiapp.model.PlaceItem
import co.marcelzequeira.colombiapp.ui.theme.BrandGreenDark
import co.marcelzequeira.colombiapp.ui.theme.BrandGreenLight
import co.marcelzequeira.colombiapp.ui.theme.BrandPurple
import co.marcelzequeira.colombiapp.ui.theme.BrandPurpleLight

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey val id: String,
    val title: String,
    val location: String,
    val date: String,
    val monthGroup: String,
    val description: String,
    val category: String,
    val imageType: String = "cocora",
    val department: String = "",
    val municipality: String = ""
) {
    fun toDomain(): PlaceItem {
        val isPurpleTag = category.equals("Cultura", ignoreCase = true)
        return PlaceItem(
            id = id,
            title = title,
            location = location,
            date = date,
            monthGroup = monthGroup,
            description = description,
            category = category,
            tagBgColor = if (isPurpleTag) BrandPurpleLight else BrandGreenLight,
            tagTextColor = if (isPurpleTag) BrandPurple else BrandGreenDark,
            imageType = imageType
        )
    }
}
