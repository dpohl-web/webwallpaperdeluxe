# web-wallpaper-plugin

To set websites as wallpaper

## Install

```bash
npm install web-wallpaper-plugin
npx cap sync
```

## API

<docgen-index>

* [`echo(...)`](#echo)
* [`setWebWallpaper(...)`](#setwebwallpaper)
* [`setTouchEventsEnabled(...)`](#settoucheventsenabled)

</docgen-index>

<docgen-api>
<!--Update the source file JSDoc comments and rerun docgen to update the docs below-->

### echo(...)

```typescript
echo(options: { value: string; }) => Promise<{ value: string; }>
```

| Param         | Type                            |
| ------------- | ------------------------------- |
| **`options`** | <code>{ value: string; }</code> |

**Returns:** <code>Promise&lt;{ value: string; }&gt;</code>

--------------------


### setWebWallpaper(...)

```typescript
setWebWallpaper(options: { url: string; }) => Promise<void>
```

| Param         | Type                          |
| ------------- | ----------------------------- |
| **`options`** | <code>{ url: string; }</code> |

--------------------


### setTouchEventsEnabled(...)

```typescript
setTouchEventsEnabled(options: { enabled: boolean; }) => Promise<void>
```

| Param         | Type                               |
| ------------- | ---------------------------------- |
| **`options`** | <code>{ enabled: boolean; }</code> |

--------------------

</docgen-api>
