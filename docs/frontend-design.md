# Remy Frontend Design and UX

This document describes a proposed product experience and visual direction for
Remy's neighborhood messaging frontend. It complements
[`frontend-integration.md`](frontend-integration.md), which documents the
backend API and integration examples.

## Product direction

Remy should feel like a trusted place to keep up with a neighborhood: quick and
comfortable for everyday conversations, clear about membership and safety, and
transparent when handling community money.

The experience should prioritize:

- **Neighborhood context:** make it clear which neighborhood the member is in.
- **Low-friction communication:** make channels and conversations easy to find.
- **Trust through clarity:** explain membership, moderation, and payment states
  in plain language.
- **Privacy by default:** show broad neighborhood locations, never expose a
  resident's exact home address, and respect the visibility of payout details.

## Information architecture

Use three primary destinations:

1. **Chats** — recent channels and conversations.
2. **Neighborhood** — neighborhood details, channel directory, members, and
   moderation tools for authorized roles.
3. **Funds** — project funds, contributions, and withdrawal activity.

On mobile, use a bottom navigation bar for these destinations. Keep the current
neighborhood in the top-level header, with a way to switch neighborhoods when
the member belongs to more than one. Put profile and account settings behind a
visible avatar or account control.

On desktop, use a persistent left sidebar for the same destinations. Chat can
use a split layout with the channel list beside the active conversation.

The backend currently supports categorized neighborhood channels, not a
general-purpose post or activity feed. Treat a feed as a separate future
product feature rather than implying it exists in the initial frontend.

## Main user journeys

### Sign up and join a neighborhood

1. Register or sign in.
2. Find an existing neighborhood or create one.
3. Show the neighborhood's broad location and description before joining.
4. After joining, explain that membership is pending verification and what
   access will become available when verified.
5. Give moderators and administrators a clear queue for reviewing pending
   members.

Do not ask for or display an exact home address as part of public neighborhood
information. A pending member should see an informative waiting state, not an
empty or broken chat and funds experience.

### Find and use a channel

- Group channels by their category: general, safety, lost and found, emergency,
  events, and marketplace.
- Show the channel name and purpose before opening it.
- Keep the message history readable and the composer easy to reach.
- Put edit, delete, and report actions in a contextual message menu. Make
  reporting available without making it a visually dominant action.
- If connection is lost, show that the channel is offline or reconnecting and
  make delivery state clear. Do not present an unconfirmed send as delivered.

Only verified members can use neighborhood channels. Use the backend's
authorization results to gate access and explain the reason when access is not
available. Do not imply read receipts or unread counts unless the frontend has
reliable read-state data.

### View and contribute to a fund

- Present each fund's purpose, current available amount, optional target, and
  recent activity.
- Explain the contribution amount and the payment handoff before sending the
  member to the hosted payment page.
- Show a contribution as pending until the backend confirms it. Do not count a
  pending contribution as available funds.
- Make the difference between gross contributed amounts and available funds
  understandable when fees or reserved withdrawals affect the balance.

Fund access and contribution actions are for verified members. Fund creation
is for verified moderators and administrators.

### Request and approve a withdrawal

- Before submission, summarize the amount, purpose, beneficiary, and payment
  method.
- Explain that the requested amount is reserved while the request is pending.
- Show approval progress as `approvalsReceived` of `requiredApprovals`, along
  with each approver's decision when available.
- Use plain-language labels based on the backend's current status. Keep
  provider-pending, approved, paid, and manually paid states distinct.
- Explain that all required administrators must approve. Make any rejection or
  cancellation and its reason visible.
- Respect the backend's masked beneficiary phone number. Only request and show
  full payout details to an authorized administrator when needed for approval.
- Distinguish provider-confirmed payouts from externally paid withdrawals
  recorded manually; do not make a manual receipt look like a verified
  provider payout.

## Screen-by-screen UX blueprint

These are the initial screen requirements. Keep layouts responsive, use the
shared spacing and component rules below, and show only actions the current
member is authorized to take.

### Shared app shell

- **Mobile:** bottom navigation for Chats, Neighborhood, and Funds. Keep the
  active neighborhood in the header and put account controls in a reachable,
  labeled menu.
- **Desktop:** persistent navigation sidebar and a content area. Use a
  channel list beside the open conversation on chat screens.
- Keep the page title and active neighborhood visible. Use the same back
  behavior, button hierarchy, status labels, and confirmation patterns across
  screens.
- Do not add badges for unread counts unless reliable read-state data exists.

### Sign in and registration

- **Layout:** one focused form with labeled fields, password visibility
  control, and a clear link between sign-in and registration.
- **Primary action:** sign in or create account, depending on the selected
  form.
- **Feedback:** validate fields inline; show authentication failure beside
  the form without clearing valid input. Disable duplicate submission and
  expose a progress state while waiting.
- **Exit/recovery:** allow switching between sign-in and registration without
  losing entered non-secret fields. Never expose or log credentials or tokens.

### Neighborhood discovery and joining

- **Layout:** neighborhood rows show name, broad location, and description;
  neighborhood creation is a separate, clearly labeled action.
- **Primary action:** open a neighborhood or join it. Explain that joining
  creates a pending membership before they submit the join request.
- **Feedback:** after joining, show the pending status and next step. Do not
  display private home addresses or ask members to publish them.
- **Empty/error states:** explain when there are no available neighborhoods;
  offer retry on load failure and preserve a neighborhood form after
  validation errors.

### Pending membership

- **Layout:** a simple status page showing the selected neighborhood, pending
  verification, and which sections require verified membership.
- **Primary action:** return to neighborhood selection or sign out; do not
  present unavailable chat or funds actions as active.
- **Feedback:** refresh the membership status when returning to the app. Move
  the member into the verified experience only after the backend confirms it.

### Chats and channel directory

- **Layout:** show channel names grouped under their category, with purpose
  text where available. On desktop, keep the list visible beside a selected
  conversation.
- **Primary action:** open a channel. Put channel creation in a clearly
  labeled action visible only to authorized moderators and administrators.
- **Empty/error states:** explain when no channels exist and whether the
  member can create one. Offer retry on load failure; distinguish an empty list
  from an access error.
- **Limits:** use backend channel categories and data. Do not imply private
  direct messages, read receipts, or unread counts unless those capabilities
  are confirmed.

### Channel conversation

- **Layout:** channel name and category at the top, chronological messages in
  the main area, and a composer anchored at the bottom. Keep the composer
  reachable on mobile and the history readable while it grows.
- **Primary action:** send a message. Show edit, delete, and report in the
  message's contextual menu; label each action.
- **Send states:** acknowledge the tap immediately, then distinguish sending,
  confirmed, failed, and unknown. Keep the draft after failure. Offer retry
  only when failure is known; if delivery is uncertain, let the member check
  the conversation before retrying to reduce duplicate messages. Never present
  an unconfirmed send as delivered.
- **Connection states:** show reconnecting/offline status without hiding the
  conversation. Do not silently drop a message typed while disconnected.
- **Destructive action:** confirm message deletion before submitting. Offer
  undo only if the backend supports reliable reversal.
- **History states:** provide loading, no-messages, load-more, and retry states.
  Do not fabricate read or delivery receipts not supplied by the backend.

### Neighborhood members and moderation

- **Layout:** show member identity and membership status; separate pending
  verification requests from verified members. Show role labels as text.
- **Member action:** explain the verification decision before a moderator or
  administrator confirms it. Reflect the changed status only after backend
  success.
- **Error states:** if the member's role no longer permits an action, explain
  that access changed and refresh the view.
- **Backend dependency:** expose member lists and pending queues only where
  corresponding backend data is available; do not build a screen around
  assumed endpoints.

### Funds overview and fund detail

- **Overview layout:** list each fund with its name, purpose, available amount,
  and target/progress when a target exists.
- **Detail layout:** show the available balance, gross contributions and
  reserved amount as distinct values where returned, followed by contribution
  and withdrawal activity.
- **Primary actions:** verified members can contribute or request a
  withdrawal; verified moderators and administrators can create funds.
- **Financial states:** make pending contributions distinct from credited
  funds. Explain that the available amount may differ from gross contributions
  because of provider fees and reserved withdrawals.
- **Empty/error states:** explain when no funds exist, show a clear permission
  message when the member is not verified, and provide retry on load failure.

### Contribution

- **Layout:** amount entry, applicable minimum, fund summary, and a final
  review of the amount before opening hosted checkout.
- **Primary action:** continue to payment. Make it clear that payment happens
  on the provider's page, not in Remy.
- **States:** validate the amount using backend constraints; show the
  contribution as pending on return until the backend confirms its status.
  Provide a way to revisit the pending contribution and refresh its status
  using a supported backend endpoint.
- **Recovery:** if checkout is interrupted, explain that the payment may still
  be processing; refresh provider/backend status before suggesting another
  payment.

### Withdrawal request

- **Layout:** collect amount, purpose, beneficiary name, and required
  beneficiary phone details. Keep optional payment-medium choice clearly
  optional.
- **Steps:** enter details, review a summary, then submit. Explain that the
  amount is reserved while the request is pending and that every required
  administrator must approve.
- **Validation:** show field-level errors and known amount constraints before
  submission. Preserve entered values if validation or submission fails.
- **Success:** show pending approval only after the backend accepts the
  request. Do not promise cancellation unless an API supports it.

### Withdrawal detail and approval

- **Layout:** show amount, purpose, current status, `approvalsReceived` of
  `requiredApprovals`, and the decisions that are visible to the current
  member.
- **Member actions:** verified members can review the request; do not expose
  full beneficiary phone details to members who receive only a masked value.
- **Approver actions:** only an administrator included in the approval list
  can access payout details and submit their decision. Explain the decision
  before submission.
- **Payout actions:** show provider payout initiation only after unanimous
  approval and only to an authorized administrator. Keep provider-pending,
  provider-confirmed paid, and manually recorded paid states distinct.
- **Recovery:** refresh the current request after approval or payout actions.
  If a request is rejected, cancelled, or changes because the administrator
  roster changed, show the backend's resulting status and reason where
  available.

### Account menu

- **Layout:** provide a consistent entry point to current-user information and
  sign out.
- **Scope:** only offer profile editing or notification preferences if the
  backend and product requirements support them. Do not make unavailable
  settings look interactive.

## Membership and state matrix

Apply authorization per neighborhood; a member may have different access in
different neighborhoods.

| State or role | Experience |
| --- | --- |
| Signed out | Sign-in and registration only |
| Pending membership | Membership status and neighborhood context; no verified-member chat or fund actions |
| Verified member | Neighborhood channels, fund viewing/contributions, and withdrawal requests |
| Verified moderator | Member actions plus channel/fund creation and member verification, as allowed by the backend |
| Verified administrator | Administrator actions, including approvals only when included in the withdrawal's required approvers |
| Suspended or removed | Explain restricted access; hide or disable protected actions and refresh membership state |

Use the backend response as the source of truth. If a role or membership state
changes while a screen is open, stop protected actions, refresh data, and
explain the change rather than showing a success-shaped fallback.

Across all screens, define and design these common states:

- **Loading:** show a non-blocking indicator or skeleton for the region being
  loaded.
- **Empty:** explain why the section is empty and show only an action the
  member can take.
- **Error:** state what failed, preserve entered data where safe, and provide
  retry when retry is appropriate.
- **Offline/stale:** identify data that may be out of date; never display stale
  financial values as confirmed current values.
- **Submitting:** prevent accidental duplicate submissions and show progress.
- **Success:** confirm only the outcome reported by the backend/provider.

## UX principles

Apply these requirements consistently across screens. They are design
acceptance criteria; validate them with prototypes and usability testing before
considering the implemented frontend compliant.

1. **Jakob's Law — use familiar patterns.** Use conventional bottom navigation
   on mobile and a persistent sidebar on desktop. Prefer recognizable,
   consistently used icons paired with text labels; do not make a custom icon
   the only way to discover an action.
2. **Fitts's Law — make important targets easy to reach.** Interactive targets
   must be at least 44 by 44px. Keep frequent mobile actions, especially
   navigation and the chat composer, within comfortable thumb reach. Do not put
   a primary action in a difficult-to-reach corner when a bottom or central
   placement is appropriate.
3. **Hick's Law — reduce choices at each step.** Keep the three primary
   destinations stable. Give each screen one visually dominant primary action,
   group channels by category, and split complex tasks such as withdrawal
   requests into clear steps. Reveal secondary or role-specific actions only
   when relevant.
4. **Visibility of system status — show what is happening.** Acknowledge local
   interactions immediately, then show loading, sent, pending, confirmed,
   failed, or offline states as appropriate. For contributions and payouts,
   never show success until the backend or payment provider confirms it.
5. **Consistency and standards — reuse the same rules.** Use shared components
   and design tokens for color, typography, spacing, controls, status labels,
   and interaction behavior. A control that looks the same should behave the
   same throughout the app.
6. **Recognition over recall — keep context visible.** Show the active
   neighborhood, channel name and category, relevant recent activity, and
   withdrawal approval progress in the interface. Use explicit labels rather
   than requiring members to remember icons, amounts, or previous steps.
7. **User control and freedom — make safe exits clear.** Provide back and
   cancel actions before a form or request is submitted. Preserve a message
   draft when navigating away where practical. Offer undo only when the
   backend can reliably reverse the action; otherwise explain whether an
   action can be cancelled before it is confirmed.
8. **Error prevention — catch mistakes before submission.** Validate fields
   inline using known backend constraints, explain amount and eligibility
   rules before payment, and show a review step for withdrawals. Confirm
   destructive actions such as deleting a message. Do not imply that a
   submitted payment or withdrawal can be reversed if it cannot.
9. **Aesthetic and minimalist design — keep screens focused.** Prioritize the
   information and primary action needed for the current task. Put secondary
   controls in contextual menus, avoid redundant decoration, and keep chat
   and financial screens visually calm.
10. **Doherty Threshold — keep interaction feedback responsive.** A local
    response such as a pressed state, validation result, or progress indicator
    should appear within 400ms. If a network operation takes longer, show
    progress and keep the result truthful; the 400ms target is for feedback,
    not a guarantee that a server or payment will finish in that time.

## Visual direction

The visual language is **warm, neighborly, and expressive**, while keeping
messages and financial actions calm and easy to scan. Use generous spacing,
softly rounded cards, and a clear hierarchy instead of applying decorative
effects to every surface.

### Color palette

| Color | Hex | Intended use |
| --- | --- | --- |
| Warm cream | `#FEF3E2` | Main background and warm surfaces |
| Amber | `#F4AE52` | Highlights, secondary surfaces, and selected accents |
| Burnt orange | `#D4621A` | Accent icons, borders, and large emphasis |
| Dark brown | `#2A1A0E` | Primary text, navigation, and strong controls |

Use dark brown for text on cream or amber. The contrast ratio is approximately
15.27:1 on cream and 8.8:1 on amber. Burnt orange on cream is approximately
3.44:1, so reserve that combination for large text or non-text accents; do not
use it for small body text. Never rely on color alone to communicate a role,
payment state, or error.

### Logo and iconography

Explore a simple mark made from a small group of abstract people, with a subtle
conversation-bubble cue. Keep the silhouette recognizable at app-icon size.
Use a consistent rounded-line icon style in the interface and pair icons with
text labels for important navigation and actions.

### Typography and components

Use a friendly, human-feeling sans-serif for headings and a highly legible
sans-serif for messages, forms, and financial details. Keep message text and
amounts especially easy to read. Use rounded corners selectively for cards,
inputs, and buttons, while retaining clear alignment and structure.

### Spacing and layout rhythm

Use a 4px base unit and this spacing scale:

| Token | Size | Typical use |
| --- | ---: | --- |
| `space-1` | 4px | Tight icon-to-label or message grouping gaps |
| `space-2` | 8px | Related controls, labels to fields, compact list rows |
| `space-3` | 12px | Message bubble padding and compact component spacing |
| `space-4` | 16px | Standard control gaps, card padding on mobile, mobile page gutters |
| `space-6` | 24px | Card padding on desktop, content group spacing, tablet gutters |
| `space-8` | 32px | Section spacing on desktop and desktop page gutters |
| `space-12` | 48px | Separation between major page sections |
| `space-16` | 64px | Large-page rhythm and spacious empty states |

Apply the scale consistently:

- Page gutters: 16px on mobile, 24px on tablet, and 32px on desktop.
- Card padding: 16px on mobile and 24px on desktop; keep adjacent cards at
  least 16px apart.
- Section spacing: 24px on mobile and 32px on desktop; use 48px between major
  sections when the page needs stronger separation.
- Forms: 8px from label to field and 16px between fields.
- Chat: 12px vertical and 16px horizontal message-bubble padding; use 4px
  between consecutive messages from the same person and 16px between message
  groups.
- Interactive targets: at least 44px tall, with enough surrounding space to
  avoid accidental taps.

Prefer these tokens over one-off values. On narrow screens, reduce outer
gutters before reducing text size or touch-target dimensions.

## Motion and interaction

Use expressive motion for small moments of feedback, not as decoration:

- A quick send confirmation and gentle arrival of new messages.
- A restrained reaction animation.
- Clear, calm transitions between payment and approval states.

Keep transitions brief, avoid delaying user actions for animation, and honor
the operating system's reduced-motion preference. Avoid celebratory effects
for withdrawals or other financial state changes.

## Responsive and accessible behavior

- Keep primary destinations and the neighborhood context easy to find at every
  viewport size.
- Provide visible keyboard focus and usable keyboard navigation.
- Use text labels and icons together for important actions and statuses.
- Maintain readable contrast, scalable text, and adequately sized touch
  targets.
- Provide clear loading, empty, offline, pending, success, and error states.
- Ensure that errors explain what happened and what the member can do next.

## Suggested first-release scope

Prioritize registration, neighborhood discovery and membership status,
categorized channels, real-time chat, message reporting, and transparent fund
and withdrawal flows. Keep the initial neighborhood experience focused on
supported channels and member tools; consider a general feed only after the
product scope and backend support are defined.

## Related documentation

- [`frontend-integration.md`](frontend-integration.md) — API routes, payloads,
  authentication, chat, and finance integration details.
- [`../README.md`](../README.md) — backend overview and setup.
