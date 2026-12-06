# Design tokens — proposed baseline

- 8 dp spacing grid; 16 dp screen padding; 20 dp card radius; controls >= 48 dp.
- Primary indigo `#5B5BD6`; background `#F6F7F9`; surface white; text `#20242C`;
  secondary text `#667085`; success `#23845B`; warning `#B7791F`; error `#B54747`;
  border `#E5E7EB`.
- Use semantic Material 3 roles, not hardcoded colors in screen composables.
- Material 3 typography scale: display for character hero, headline for screens,
  title for cards, body for descriptions, label for metadata.
- Reusable components: ScreenHeader, SummaryCard, ProgressCard, TaskRow, HabitRow,
  HabitProgressEntry, QuestCard, RewardPreview, AttributeRow, SkillRow, FamilyGoalCard,
  ContributionBreakdown, EmptyState, ErrorState, OfflineBanner, PendingSyncBanner,
  ConfirmActionDialog, FilterChips, DateSelector.
- Accessibility: font scaling, content descriptions, 48dp targets, contrast AA where applicable,
  never communicate status by color alone, predictable focus order.
- Dark theme, brand, logo and illustration direction remain open.
