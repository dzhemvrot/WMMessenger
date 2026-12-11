# Task 3: Extensible Messaging UI Implementation Plan

Build extensible component-based message list and detail view with messaging state flow and Cloudflare backend integration.

## Proposed Changes

### Data & Domain Layer

#### [MODIFY] [Message.kt](file:///C:/Users/linis/AndroidStudioProjects/WMMessenger/app/src/main/java/com/example/wmmessenger/data/model/Message.kt)
- Add `SYSTEM` to `MessageType` enum (`TEXT`, `IMAGE`, `CUSTOM_ACTION`, `FILE`, `AUDIO`, `SYSTEM`).

#### [MODIFY] [MessagingRepository.kt](file:///C:/Users/linis/AndroidStudioProjects/WMMessenger/app/src/main/java/com/example/wmmessenger/data/repository/MessagingRepository.kt)
- Add repository methods for audio, file messages, status updates, and retries.

#### [MODIFY] [MessagingRepositoryImpl.kt](file:///C:/Users/linis/AndroidStudioProjects/WMMessenger/app/src/main/java/com/example/wmmessenger/data/repository/MessagingRepositoryImpl.kt)
- Implement `sendFileMessage`, `sendAudioMessage`, and `retryMessage`.

---

### UI Layer

#### [NEW] [ChatDetailUiState.kt](file:///C:/Users/linis/AndroidStudioProjects/WMMessenger/app/src/main/java/com/example/wmmessenger/ui/chat/ChatDetailUiState.kt)
#### [NEW] [ChatDetailViewModel.kt](file:///C:/Users/linis/AndroidStudioProjects/WMMessenger/app/src/main/java/com/example/wmmessenger/ui/chat/ChatDetailViewModel.kt)
#### [NEW] Extensible Message Components
#### [MODIFY] [ChatDetailScreen.kt](file:///C:/Users/linis/AndroidStudioProjects/WMMessenger/app/src/main/java/com/example/wmmessenger/ui/chat/ChatDetailScreen.kt)
#### [MODIFY] [AppNavigation.kt](file:///C:/Users/linis/AndroidStudioProjects/WMMessenger/app/src/main/java/com/example/wmmessenger/ui/navigation/AppNavigation.kt)

## Verification Plan
- Unit tests (`ChatDetailViewModelTest.kt`)
- `./gradlew assembleDebug`
- `./gradlew testDebugUnitTest`
