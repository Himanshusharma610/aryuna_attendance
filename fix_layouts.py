import re
import os

files_to_process = [
    'app/src/main/res/layout/activity_main.xml',
    'app/src/main/res/layout/activity_attendance.xml',
    'app/src/main/res/layout/bottom_sheet_export.xml'
]

replacements = {
    'Add New Student': '@string/btn_add_student',
    'Mark Student Attendance': '@string/btn_mark_attendance',
    'Add New Volunteer': '@string/btn_add_volunteer',
    'Mark Volunteer Attendance': '@string/btn_mark_volunteer_attendance',
    'Generate Excel Reports': '@string/btn_export_reports',
    'Submit Attendance': '@string/btn_submit_attendance',
    'Export to Excel (.xlsx)': '@string/btn_export_excel',
    'Select Date': '@string/btn_select_date',
    'Select Month': '@string/btn_select_month',
    'Start Date': '@string/btn_start_date',
    'End Date': '@string/btn_end_date'
}

for filepath in files_to_process:
    with open(filepath, 'r') as f:
        content = f.read()

    # Replace texts
    for text, resource in replacements.items():
        content = content.replace(f'android:text="{text}"', f'android:text="{resource}"')

    # Replace heights in MaterialButton
    def height_replacer(match):
        height = match.group(1)
        if height != 'wrap_content' and height.endswith('dp'):
            # Replace android:layout_height="XXdp" with android:layout_height="wrap_content" and android:minHeight="XXdp"
            return f'android:layout_height="wrap_content"\n                android:minHeight="{height}"'
        return match.group(0)

    # We need to do this specifically inside MaterialButton tags, but replacing all layout_height="XXdp" for MaterialButton is a bit complex with regex.
    # A simpler approach: find all <com.google.android.material.button.MaterialButton to /> and replace height inside it.
    
    def button_replacer(match):
        button_content = match.group(0)
        button_content = re.sub(r'android:layout_height="(5[0-9]dp|6[0-9]dp)"', height_replacer, button_content)
        return button_content

    content = re.sub(r'<com\.google\.android\.material\.button\.MaterialButton[\s\S]*?/>', button_replacer, content)

    with open(filepath, 'w') as f:
        f.write(content)

print("Done replacing.")
