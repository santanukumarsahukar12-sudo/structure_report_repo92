package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMono

data class ValuationStepInfo(
  val number: Int,
  val shortTitle: String,
  val isComplete: Boolean,
)

/**
 * Pinned top step-by-step progress & navigation strip.
 * Lets users see completion status across Steps 1–4, tap any step to jump straight there,
 * or press the smart "Next" button to advance through the valuation flow.
 */
@Composable
fun StepByStepBar(
  steps: List<ValuationStepInfo>,
  activeStep: Int,
  onStepSelected: (Int) -> Unit,
  onNextStepClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val completedCount = steps.count { it.isComplete }
  val targetProgress = (completedCount.toFloat() / steps.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
  val animatedProgress by animateFloatAsState(
    targetValue = targetProgress,
    animationSpec = tween(durationMillis = 260),
    label = "step_progress",
  )

  Surface(
    color = MaterialTheme.colorScheme.surface,
    modifier = modifier.fillMaxWidth().testTag("step_by_step_bar"),
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
      ) {
        steps.forEach { step ->
          val isActive = step.number == activeStep
          val badgeBg by animateColorAsState(
            targetValue = when {
              step.isComplete -> MaterialTheme.colorScheme.primary
              isActive -> MaterialTheme.colorScheme.onSurface
              else -> MaterialTheme.colorScheme.surfaceVariant
            },
            label = "badge_bg_${step.number}",
          )
          val badgeFg = when {
            step.isComplete -> MaterialTheme.colorScheme.onPrimary
            isActive -> MaterialTheme.colorScheme.surface
            else -> MaterialTheme.colorScheme.onSurfaceVariant
          }

          Column(
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 48.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable { onStepSelected(step.number) }
              .padding(horizontal = 2.dp, vertical = 4.dp)
              .testTag("step_pill_${step.number}"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Box(
                modifier = Modifier
                  .size(20.dp)
                  .clip(CircleShape)
                  .background(badgeBg),
                contentAlignment = Alignment.Center,
              ) {
                if (step.isComplete) {
                  Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "Step ${step.number} complete",
                    tint = badgeFg,
                    modifier = Modifier.size(13.dp),
                  )
                } else {
                  Text(
                    text = step.number.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                      fontFamily = JetBrainsMono,
                      fontWeight = FontWeight.Bold,
                    ),
                    color = badgeFg,
                  )
                }
              }
              Text(
                text = step.shortTitle,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (isActive || step.isComplete) FontWeight.Bold else FontWeight.Medium,
                color = when {
                  isActive -> MaterialTheme.colorScheme.onSurface
                  step.isComplete -> MaterialTheme.colorScheme.primary
                  else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Box(
              modifier = Modifier
                .fillMaxWidth(0.75f)
                .height(2.dp)
                .clip(CircleShape)
                .background(
                  if (isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
                ),
            )
          }
        }

        // Smart "Next →" button advancing to next step (1 -> 2 -> 3 -> 4)
        val nextStepNum = if (activeStep < steps.size) activeStep + 1 else 1
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (activeStep < steps.size) {
            MaterialTheme.colorScheme.primary
          } else {
            MaterialTheme.colorScheme.surfaceVariant
          },
          modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onNextStepClick() }
            .testTag("step_next_button"),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = if (activeStep < steps.size) "Step $nextStepNum" else "Top",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = if (activeStep < steps.size) {
                MaterialTheme.colorScheme.onPrimary
              } else {
                MaterialTheme.colorScheme.onSurfaceVariant
              },
            )
            if (activeStep < steps.size) {
              Spacer(Modifier.width(2.dp))
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Go to step $nextStepNum",
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(14.dp),
              )
            }
          }
        }
      }

      LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier.fillMaxWidth().height(2.5.dp),
        color = MaterialTheme.colorScheme.primary,
        trackColor = MaterialTheme.colorScheme.outlineVariant,
      )
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
    }
  }
}
