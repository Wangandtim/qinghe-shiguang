-- Match the category values already used by the project's food records.
UPDATE sys_dict_data SET dict_label = '肉类' WHERE dict_type = 'food_type' AND dict_value = '3' AND dict_label = '水果';
UPDATE sys_dict_data SET dict_label = '水果' WHERE dict_type = 'food_type' AND dict_value = '5' AND dict_label = '肉类';
