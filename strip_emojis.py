import os
import re

directory = '/home/himanshu/Music/founda/app/src/main'
# The list of emojis and symbols to remove. We also remove up to two following spaces to clean up strings like "✅  Text".
emoji_pattern = re.compile(r'[\U0001F50D\u2605\u2705\U0001F4C5\U0001F464\u26A0\uFE0F\U0001F4CA\u274C\u2795\U0001F4CB\u2713]+\s*')

for root, _, files in os.walk(directory):
    for file in files:
        if file.endswith('.kt') or file.endswith('.xml'):
            filepath = os.path.join(root, file)
            with open(filepath, 'r', encoding='utf-8') as f:
                content = f.read()
            
            # Sub out the emojis
            new_content = emoji_pattern.sub('', content)
            
            if new_content != content:
                with open(filepath, 'w', encoding='utf-8') as f:
                    f.write(new_content)
                print(f"Cleaned {filepath}")
