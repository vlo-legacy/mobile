# Private variable setup
- Create a `local.properties` file in the root directory of the project.
- Add the following lines to the `local.properties` file, replacing the placeholder values with your actual API keys:
  ```
    INSTANA_API_KEY=<contact dev ops, infra developer for Instana API key>
  ```

# Project code structure

```
Quote/                            # Root project directory
├── app/                          # App module
│   ├── ...                       
├── dynamicfeature/               # Dynamic Feature Modules 
│   ├── df1                       # Dynamic feature 1 <- Not yet implemented
│   ├── df2                       # Dynamic feature 2 <- Not yet implemented
├── core/                         # Core/Library Modules
│   ├── common/                   # Common module
│   │   ├── ...                       
│   ├── designsystem/             # Design system module
│   │   ├── ...
│   ├── domain/                   # Domain module
│   │   ├── ...
│   ├── l10n/                     # Localization module
│   │   ├── ...
│   ├── local/                    # Local data module
│   │   ├── ...
│   ├── model/                    # Model module
│   │   ├── ...
│   ├── network/                  # Network module 
│   │   ├── ...
│   ├── remote/                   # Remote data module 
│   │   ├── ...
│   ├── resource/                 # Remote data module 
│   │   ├── ...
├── features/                     # Feature Modules
│   ├── quotes/                   # Quotes module
│   │   ├── ...
│   ├── profile/                  # Profile module
│   │   ├── ...
│   ├── favorite/                 # Favorite module
│   │   ├── ... 
│   ├── quotedetail/              # Quote Detail module
│   │   ├── ...
├── build.gradle.kts              # Build script
├── gradle                        # Build script
│   ├── libs.versions.toml        # Library versions
├── settings.gradle.kts           # Settings script
```



