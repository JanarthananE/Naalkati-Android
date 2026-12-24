<ScrollView xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="#101A2A"
    android:fillViewport="true"
    android:clipToPadding="false">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="vertical"
        android:paddingStart="16dp"
        android:paddingEnd="16dp"
        android:paddingTop="12dp"
        android:paddingBottom="24dp">

        <TextView
            android:id="@+id/brand"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="நாள்காட்டி  •  NAALKATI"
            android:textColor="#E4C77D"
            android:textSize="24sp"
            android:textStyle="bold"
            android:gravity="center"
            android:padding="8dp" />

        <TextView
            android:id="@+id/location"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="இடம் கண்டறியப்படுகிறது…"
            android:textColor="#D8DCE4"
            android:textSize="13sp"
            android:gravity="center"
            android:padding="6dp" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center_vertical"
            android:paddingTop="12dp"
            android:paddingBottom="8dp">

            <Button
                android:id="@+id/prevDay"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:minWidth="0dp"
                android:minHeight="0dp"
                android:padding="0dp"
                android:text="‹"
                android:textSize="25sp"
                android:contentDescription="Previous day" />

            <TextView
                android:id="@+id/dateText"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1"
                android:gravity="center"
                android:paddingStart="6dp"
                android:paddingEnd="6dp"
                android:text="இன்றைய நாள்"
                android:textColor="#FFFFFF"
                android:textSize="20sp"
                android:textStyle="bold" />

            <Button
                android:id="@+id/nextDay"
                android:layout_width="48dp"
                android:layout_height="48dp"
                android:minWidth="0dp"
                android:minHeight="0dp"
                android:padding="0dp"
                android:text="›"
                android:textSize="25sp"
                android:contentDescription="Next day" />
        </LinearLayout>

        <TextView
            android:id="@+id/weekday"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textColor="#D6B46A"
            android:textSize="16sp"
            android:gravity="center"
            android:paddingBottom="16dp" />

        <TextView
            android:id="@+id/sectionTitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="இன்றைய பஞ்சாங்கம்"
            android:textColor="#E4C77D"
            android:textStyle="bold"
            android:textSize="17sp"
            android:paddingTop="8dp"
            android:paddingBottom="12dp" />

        <!-- Row 1 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:weightSum="2">

            <include
                android:id="@+id/sunriseTile"
                layout="@layout/info_tile"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />

            <include
                android:id="@+id/sunsetTile"
                layout="@layout/info_tile"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />
        </LinearLayout>

        <!-- Row 2 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:weightSum="2">

            <include
                android:id="@+id/rahuTile"
                layout="@layout/info_tile"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />

            <include
                android:id="@+id/yamaTile"
                layout="@layout/info_tile"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />
        </LinearLayout>

        <!-- Row 3 -->
        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:weightSum="2">

            <include
                android:id="@+id/kuligaiTile"
                layout="@layout/info_tile"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />

            <include
                android:id="@+id/nallaTile"
                layout="@layout/info_tile"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_weight="1" />
        </LinearLayout>

        <TextView
            android:id="@+id/specialDay"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:layout_marginTop="10dp"
            android:padding="16dp"
            android:background="@drawable/naalkati_panel"
            android:text="சிறப்பு நாள் / விடுமுறை: தரவு மூலம் இணைக்கப்படவில்லை"
            android:textColor="#F1E7D0"
            android:textSize="14sp" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="horizontal"
            android:gravity="center"
            android:paddingTop="14dp"
            android:paddingBottom="8dp">

            <Button
                android:id="@+id/languageButton"
                android:layout_width="0dp"
                android:layout_height="48dp"
                android:layout_weight="1"
                android:layout_marginEnd="6dp"
                android:minWidth="0dp"
                android:text="English" />

            <Button
                android:id="@+id/locationButton"
                android:layout_width="wrap_content"
                android:layout_height="48dp"
                android:layout_marginStart="6dp"
                android:minWidth="76dp"
                android:text="GPS" />
        </LinearLayout>

        <TextView
            android:id="@+id/sourceStatus"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:textColor="#AAB4C4"
            android:textSize="12sp"
            android:padding="10dp"
            android:lineSpacingExtra="3dp"
            android:text="திருக்கணிதம் மற்றும் சரிபார்க்கப்பட்ட தரவு மூலம் இன்னும் இணைக்கப்படவில்லை." />

        <TextView
            android:id="@+id/calendarHint"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="தேதியை மாற்ற இடது அல்லது வலது அம்புகளைப் பயன்படுத்தவும்."
            android:textColor="#AAB4C4"
            android:textSize="12sp"
            android:padding="8dp" />

    </LinearLayout>
</ScrollView>
