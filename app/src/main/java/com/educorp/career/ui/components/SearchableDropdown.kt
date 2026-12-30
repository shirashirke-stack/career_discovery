package com.educorp.career.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchableDropdown(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  options: List<String>,
  modifier: Modifier = Modifier,
  placeholder: String = "Type to search or select..."
) {
  var expanded by remember { mutableStateOf(false) }

  // Show all options if dropdown opens with exact match or blank, filter only during active typing
  val filteredOptions = remember(value, options, expanded) {
    if (!expanded || value.isBlank() || options.contains(value.trim())) {
      options
    } else {
      val matching = options.filter { it.contains(value.trim(), ignoreCase = true) }
      matching.ifEmpty { options }
    }
  }

  ExposedDropdownMenuBox(
    expanded = expanded,
    onExpandedChange = { expanded = it },
    modifier = modifier.fillMaxWidth()
  ) {
    OutlinedTextField(
      value = value,
      onValueChange = {
        onValueChange(it)
        expanded = true
      },
      label = { Text(label) },
      placeholder = { Text(placeholder) },
      trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
      colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
      modifier = Modifier
        .fillMaxWidth()
        .menuAnchor(MenuAnchorType.PrimaryEditable)
    )

    if (filteredOptions.isNotEmpty()) {
      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier = Modifier.heightIn(max = 280.dp)
      ) {
        filteredOptions.forEach { selectionOption ->
          DropdownMenuItem(
            text = { Text(selectionOption, style = DesignTokens.typeBody) },
            onClick = {
              onValueChange(selectionOption)
              expanded = false
            }
          )
        }
      }
    }
  }
}
